package izh.services.ddt.caserun

import java.util.Map
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import izh.services.ddt.consts.DataConsts;
import izh.services.ddt.extracted.FuncExpr;
import izh.services.ddt.extracted.ReplaceableExpr;
import izh.services.ddt.utils.MiscUtils;
import izh.services.ddt.utils.ReflectionUtils;
import groovy.json.JsonOutput;

/**
 * To resolve "${}" or "$${}" like variables, and "#functionNameToCall()" or "##functionNameToCall()" like dynamic values.
 * 
 * @author yzhu02
 */
class DefaultVariablesResolver implements VariablesResolver {

    /**
     * To resolve "${}" or "$${}" like variables, and "#functionNameToCall()" or "##functionNameToCall()" like dynamic values.
     * 
     * @param originalStr
     * @param config
     * @param session
     * @param testSuiteInstance
     * @return
     */
    @Override
    String resolve(String originalStr, Map<String, Object> config, Map<String, Object> session, Map<String, Object> resolvedRequest, Object testSuiteInstance) {
        originalStr = resolveVariables(originalStr, config, session, resolvedRequest);
        originalStr = resolveFuncs(originalStr, config, session, testSuiteInstance);
        return originalStr;
    }
    
    @Override
    String resolveVariables(String originalStr, Map<String, Object> config, Map<String, Object> session, Map<String, Object> resolvedRequest) {
        originalStr = _resolveVariablesWithOverwriteSupport(originalStr, config, session, resolvedRequest);
        return originalStr;
    }

//    String resolveVariables(String originalStr, Map<String, Object> config, Map<String, Object> session) {
//        if (!originalStr) {
//            return originalStr;
//        }
//        String targetStr = originalStr;
//        while (MiscUtils.containsVariable(targetStr)) {
//            // First, try to resolve with $${var}
//            while (targetStr.contains(DataConsts.VARIABLE_QUOTE_REPLACEABLE_START)) {
//                targetStr = _resolveVariables(targetStr, config, session, true);
//                if (targetStr.equals(originalStr)) {
//                    throw new RuntimeException("Unable to resolve \$\${} varialble for string: ${targetStr}");
//                }
//            }
//            // Then, resolve with ${var}
//            targetStr = _resolveVariables(targetStr, config, session, false);
//            if (targetStr.equals(originalStr)) {
//                break;
//            } else {
//                originalStr = targetStr;
//            }
//        }
//        return targetStr;
//    }
    
    String resolveFuncs(String originalStr, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        originalStr = _resolveFuncsWithOverwriteSupport(originalStr, config, session, testSuiteInstance);
//        originalStr = _resolveFuncs(originalStr, session, testSuiteInstance, true);
//        originalStr = _resolveFuncs(originalStr, session, testSuiteInstance, false);
        return originalStr;
    }
    
//    /**
//     * To resolve "${}" or "$${}" like variables for given string with given variable store.
//     * 
//     * @param originalStr
//     * @param config
//     * @param session
//     * @param quoteReplaceable
//     * 
//     * @return the resolved string
//     */
//    private String _resolveVariables(String originalStr, Map<String, Object> config, Map<String, Object> session, boolean quoteReplaceable) {
//        List<String> wrappedVarNames = MiscUtils.extractVariables(originalStr, true, quoteReplaceable);
//        if (CollectionUtils.isEmpty(wrappedVarNames)) {
//            return originalStr;
//        }
//        SessionAccessHelper sessionHelper = new SessionAccessHelper();
//        for (String varNameWrapped : wrappedVarNames) {
//            String varNameStripped = MiscUtils.extractVariable(varNameWrapped, false, quoteReplaceable);
//            String varValueStr = null;
//            if (config != null) {
//                try {
//                    Object nestedVal = MiscUtils.getValueByNestedKey(config, varNameStripped);
//                    if (nestedVal instanceof Map || nestedVal instanceof List) {
//                        varValueStr = JsonOutput.toJson(nestedVal);
//                    } else if (nestedVal != null) {
//                        varValueStr = nestedVal.toString();
//                    }
//                } catch (Exception e) {}
//            }
//            if (session != null) {
//                Object varValueObj = sessionHelper.readFromSession(session, varNameStripped);
//                if (varValueObj != null) {
//                    varValueStr = varValueObj.toString();
//                }
//            }
//            if (varValueStr != null) {
//                if (quoteReplaceable) {
//                    originalStr = originalStr.replace("\"${varNameWrapped}\"", varValueStr);
//                }
//                originalStr = originalStr.replace(varNameWrapped, varValueStr);
//            }
//        }
//        return originalStr;
//    }
    
    /**
     * This method currently is to resolve $${} or ${} variables and possibly with overwrite in request or response body.
     * 
     * @param originalStr
     * @param config
     * @param session
     * @return
     */
    private String _resolveVariablesWithOverwriteSupport(String originalStr, Map<String, Object> config, Map<String, Object> session, Map<String, Object> resolvedRequest) {
        List<ReplaceableExpr> variablesWithOverwrites = MiscUtils.extractVariablesAndOverwrites(originalStr);
        if (CollectionUtils.isEmpty(variablesWithOverwrites)) {
            return originalStr;
        }
        SessionAccessHelper sessionHelper = new SessionAccessHelper();
        while (CollectionUtils.isNotEmpty(variablesWithOverwrites)) {
            boolean replaced = false;
            variablesWithOverwrites.each { replExpr ->
                String varNameStripped = replExpr.replaceLookupKey;
                String varValueStr = null;
                if (config != null) {
                    try {
                        Object nestedVal = MiscUtils.getValueByNestedKey(config, varNameStripped);
                        if (nestedVal instanceof Map || nestedVal instanceof List) {
                            varValueStr = JsonOutput.toJson(nestedVal);
                        } else if (nestedVal != null) {
                            varValueStr = nestedVal.toString();
                        }
                    } catch (Exception e) {}
                }
                if (session != null) {
                    Object varValueObj = sessionHelper.readFromSession(session, varNameStripped);
                    if (varValueObj instanceof Map || varValueObj instanceof List) {
                        varValueStr = JsonOutput.toJson(varValueObj);
                    } else if (varValueObj != null) {
                        varValueStr = varValueObj.toString();
                    }
                }
                if (resolvedRequest != null) {
                    String requestPrefix = "${DataConsts.REQUEST_KEY}.";
                    if (varNameStripped.startsWith(requestPrefix)) {
                        String reqPropPath = varNameStripped.substring(requestPrefix.length());
                        Object reqVal = MiscUtils.getValueByNestedKey(resolvedRequest, reqPropPath);
                        if (reqVal == null) {
                            //To make 'body' part optional
                            String bodyPrefix = "${DataConsts.BODY_KEY}.";
                            if (reqPropPath.startsWith(bodyPrefix)) {
                                //If already starts with 'body.' then try to look at path without 'body.' part
                                reqPropPath = reqPropPath.substring(bodyPrefix.length());
                            } else {
                                //If not start with 'body.' then try to look at path with 'body.' prefix
                                reqPropPath = bodyPrefix + reqPropPath;
                            }
                            //try to get data with modified path
                            reqVal = MiscUtils.getValueByNestedKey(resolvedRequest, reqPropPath);
                        }
                        if (reqVal instanceof Map || reqVal instanceof List) {
                            varValueStr = JsonOutput.toJson(reqVal);
                        } else if (reqVal != null) {
                            varValueStr = reqVal.toString();
                        }
                    }
                }
                if (varValueStr != null) {
                    if (StringUtils.isNotEmpty(replExpr.overwriteJson)) {
                        varValueStr = MiscUtils.overwriteJsonWithFlatten(varValueStr, replExpr.overwriteJson);
                    }
                    originalStr = originalStr.replace(replExpr.replaceableTarget, varValueStr);
                    replaced = true;
                }
            }
            if (!replaced) {
                break; //avoid infinite loop when some variable not able to resolve
            }
            variablesWithOverwrites = MiscUtils.extractVariablesAndOverwrites(originalStr);
        }
        return originalStr;
    }
    
//    /**
//     * To resolve "#functionNameToCall()" or "##functionNameToCall()" like dynamic values for given string.
//     * 
//     * @param originalStr
//     * @param session
//     * @param testSuiteInstance
//     * @param quoteReplaceable
//     * 
//     * @return the resolved string
//     */
//    private String _resolveFuncs(String originalStr, Map<String, Object> session, Object testSuiteInstance, boolean quoteReplaceable) {
//        List<String> wrappedFuncs = MiscUtils.extractFuncs(originalStr, true, quoteReplaceable);
//        if (CollectionUtils.isEmpty(wrappedFuncs)) {
//            return originalStr;
//        }
//        for (String funcWrapped : wrappedFuncs) {
//            String funcName = MiscUtils.extractFunc(funcWrapped, false, quoteReplaceable);
//            Object funcResult = ReflectionUtils.lookupAndInvokeFunction(funcName, testSuiteInstance, config, session, null);
//            if (funcResult != null) {
//                if (quoteReplaceable) {
//                    originalStr = originalStr.replace("\"${funcWrapped}\"", funcResult.toString());
//                }
//                originalStr = originalStr.replace(funcWrapped, funcResult.toString());
//            }
//        }
//        return originalStr;
//    }
    
    /**
     * To resolve "#functionNameToCall()" or "##functionNameToCall()" like dynamic values for given string,
     * and possibly with parameter which can be json string or ${} like variable.
     *
     * @param originalStr
     * @param session
     * @param testSuiteInstance
     *
     * @return the resolved string
     */
    private String _resolveFuncsWithOverwriteSupport(String originalStr, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        List<FuncExpr> funcExprs = MiscUtils.extractFuncExprs(originalStr);
        if (CollectionUtils.isEmpty(funcExprs)) {
            return originalStr;
        }
        funcExprs.each { funcExpr ->
            Object funcResult = ReflectionUtils.lookupAndInvokeFunc(funcExpr, testSuiteInstance, config, session, this);
            if (funcResult != null) {
                originalStr = MiscUtils.replaceFirstSubStr(originalStr, funcExpr.completeExpr, funcResult.toString());
            }
        };
        return originalStr;
    }
}
