package izh.services.ddt.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import com.google.gson.JsonParser;
import izh.services.ddt.consts.ConfigConsts;
import izh.services.ddt.consts.DataConsts;
import izh.services.ddt.consts.RegExps;
import izh.services.ddt.extracted.FuncExpr;
import izh.services.ddt.extracted.InclReplaceableExpr
import izh.services.ddt.extracted.ReplaceableExpr;
import groovy.json.JsonOutput;
import groovy.json.JsonSlurper;

/**
 * @author yzhu02
 */
abstract class MiscUtils {

    static String replaceFirstSubStr(String s, String target, String replacement) {
        if (s == null || target == null) {
            return s;
        }
        int startInx = s.indexOf(target);
        if (startInx < 0) {
            return s;
        }
        return s.substring(0, startInx) + replacement + s.substring(startInx + target.length());
    }

    static boolean isJsonString(String str) {
        if (str == null) {
            return false;
        }
        str = str.trim();
        return str.startsWith('{') && str.endsWith('}') || str.startsWith('[') && str.endsWith(']');
    }

    static boolean isVariable(String str) {
        return StringUtils.isEmpty(str) ? false : str.startsWith(DataConsts.VARIABLE_START) || str.startsWith(DataConsts.VARIABLE_QUOTE_REPLACEABLE_START);
    }

    static boolean containsVariable(String str) {
        return StringUtils.isEmpty(str) ? false : str.contains(DataConsts.VARIABLE_START) || str.contains(DataConsts.VARIABLE_QUOTE_REPLACEABLE_START);
    }

    static String extractVariable(String varContained, boolean keepWrapped) {
        return extractVariable(varContained, keepWrapped, false);
    }

    static String extractVariable(String varContained, boolean keepWrapped, boolean quoteReplaceable) {
        List<String> variables = extractVariables(varContained, keepWrapped, quoteReplaceable);
        return CollectionUtils.isNotEmpty(variables) ? variables.get(0) : null;
    }

    static List<String> extractVariables(String varContained, boolean keepWrapped) {
        return extractVariables(varContained, keepWrapped, false);
    }

    static List<String> extractVariables(String varContained, boolean keepWrapped, boolean quoteReplaceable) {
        if (quoteReplaceable) {
            return extractFromEnclosed(varContained, keepWrapped, DataConsts.VARIABLE_QUOTE_REPLACEABLE_START, DataConsts.VARIABLE_END);
        } else {
            return extractFromEnclosed(varContained, keepWrapped, DataConsts.VARIABLE_START, DataConsts.VARIABLE_END);
        }
    }

    private static List<String> extractFromEnclosed(String str, boolean keepWrapped, String wrapperStart, String wrapperEnd) {
        if (str == null) {
            return null;
        }
        List<String> result = [];
        if (StringUtils.isEmpty(str)) {
            return result;
        }
        int beginInx = str.lastIndexOf(wrapperStart);
        while (beginInx >= 0) {
            int endInx = str.indexOf(wrapperEnd, beginInx + wrapperStart.length());
            if (endInx > beginInx) {
                if (keepWrapped) {
                    result.add(str.substring(beginInx, endInx + wrapperEnd.length()));
                } else {
                    result.add(str.substring(beginInx + wrapperStart.length(), endInx));
                }
            }
            if (endInx > 0 && endInx < str.length() - wrapperStart.length() - wrapperEnd.length()) {
                str = str.substring(0, beginInx);
                beginInx = str.lastIndexOf(wrapperStart);
            } else {
                beginInx = -1;
            }
        }
        return result;
    }

    static boolean isScript(String str) {
        return StringUtils.isEmpty(str) ? false : str.startsWith(DataConsts.SCRIPT_START);
    }

    static boolean isFunc(String str) {
        return StringUtils.isEmpty(str) ? false : str.startsWith(DataConsts.FUNC_START) || str.startsWith(DataConsts.FUNC_QUOTE_REPLACEABLE_START);
    }

    static String extractFunc(String str, boolean keepWrapped) {
        return extractFunc(str, keepWrapped, false);
    }

    static String extractFunc(String str, boolean keepWrapped, boolean quoteReplaceable) {
        List<String> funcs = extractFuncs(str, keepWrapped, quoteReplaceable);
        return CollectionUtils.isNotEmpty(funcs) ? funcs.get(0) : null;
    }

    static List<String> extractFuncs(String str, boolean keepWrapped) {
        return extractFuncs(str, keepWrapped, false);
    }

    static List<String> extractFuncs(String str, boolean keepWrapped, boolean quoteReplaceable) {
        if (quoteReplaceable) {
            return extractFromEnclosed(str, keepWrapped, DataConsts.FUNC_QUOTE_REPLACEABLE_START, DataConsts.FUNC_END);
        } else {
            return extractFromEnclosed(str, keepWrapped, DataConsts.FUNC_START, DataConsts.FUNC_END);
        }
    }
    
    static String getParentPath(String path) {
        if (path == null) {
            return null;
        }
        int lastDotInx = path.lastIndexOf('.');
        return lastDotInx > 0 ? path.substring(0, lastDotInx) : "";
    }

    static String makeUrl(String base, String path) {
        if (base == null) {
            return path;
        }
        if (path == null) {
            return base;
        }
        String pathSeparator = "/";
        if (base.endsWith(pathSeparator)) {
            if (path.startsWith(pathSeparator)) {
                return base.substring(0, base.length() - 1) + path;
            } else {
                return base + path;
            }
        } else {
            if (path.startsWith(pathSeparator)) {
                return base + path;
            } else {
                return base + pathSeparator + path;
            }
        }
    }
    
    static String[] extractStringArray(String str, boolean encloseStrict) {
        if (str == null) {
            return null;
        }
        if (str.startsWith("[") && str.endsWith("]")) {
            str = str.substring(1, str.length() - 1);
        } else if (encloseStrict) {
            return null;
        }
        String[] substrs = str.split(",");
        for (int i = 0; i < substrs.length; ++i) {
            substrs[i] = substrs[i].trim();
        }
        return substrs;
    }

    static boolean containsAny(Object[] where, Object[] anyOfToFind) {
        if (ArrayUtils.isEmpty(where) || ArrayUtils.isEmpty(anyOfToFind)) {
            return false;
        }
        for (Object any : anyOfToFind) {
            if (ArrayUtils.contains(where, any)) {
                return true;
            }
        }
        return false;
    }
    
    static FuncExpr extractFuncExpr(String sourceText) {
        List<FuncExpr> funcExprs = extractFuncExprs(sourceText);
        return CollectionUtils.isNotEmpty(funcExprs) ? funcExprs.get(0) : null;
    }
    
    static List<FuncExpr> extractFuncExprs(String sourceText) {
        List<FuncExpr> result = [];
        if (StringUtils.isEmpty(sourceText)) {
            return result;
        }
        if (!sourceText.contains(DataConsts.FUNC_START)) {
            return result;
        }
        Matcher m = RegExps.PATTERN_FUNC_WITH_PARAM.matcher(sourceText);
        while (m.find()) {
            FuncExpr funcExpr = new FuncExpr();
            if (StringUtils.isEmpty(m.group(3))) { // Single #funcName()
                funcExpr.completeExpr =  m.group(4); //Example: #createCart(${default_request_payload.CREATE_CART})
            } else { // Double ##funcName()
                if (StringUtils.isEmpty(m.group(1))) { // Without double quote
                    funcExpr.completeExpr = m.group(2); // Double ##funcName()
                } else { //With double quote
                    funcExpr.completeExpr = m.group(0); // Double quoted: "##funcName()"
                }
            }
            funcExpr.funcName = m.group(5); //Example: createCart
            funcExpr.paramExpr = m.group(6); //Example: ${default_request_payload.CREATE_CART} << {location.isZipLocated: false}
            
            result.add(funcExpr);
        }
        return result;
    }

    static List<ReplaceableExpr> extractVariablesAndOverwrites(String sourceText) {
        List<ReplaceableExpr> result = [];
        if (StringUtils.isEmpty(sourceText)) {
            return result;
        }
        if (!sourceText.contains(DataConsts.VARIABLE_START)) {
            return result;
        }
        List<FuncExpr> funcExprs = extractFuncExprs(sourceText);
        if (CollectionUtils.isNotEmpty(funcExprs)) {
            //Temporarily replace function expressions to exclude ${} or $${} variables in parameter to be extracted.
            for (int i = 0; i < funcExprs.size(); ++i) {
                FuncExpr funcExpr = funcExprs.get(i);
                String tempReplToken = "%${funcExpr.funcName}_${i}%"; //The function expression will be temporarily enclosed as %funcName__0%
                sourceText = MiscUtils.replaceFirstSubStr(sourceText, funcExpr.completeExpr, tempReplToken);
            }
        }
        Matcher m = RegExps.PATTERN_VARIABLE_WITH_OVERWRITE.matcher(sourceText);
        while (m.find()) {
            //Example:
            //Key (if with $$): "$${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}"
            //Key (if with $): ${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}
            //Value[0]: default_add_item_to_cart_body.addRegularItemPayload
            //Value[1]: {quantity: 2}
            
            ReplaceableExpr replExpr = new ReplaceableExpr();
            if (StringUtils.isEmpty(m.group(3))) { // Single dollar: ${variable.name}
                replExpr.replaceableTarget =  m.group(4); // Example: ${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}
            } else { // Double dollar $${variable.name}
                if (StringUtils.isEmpty(m.group(1))) { // Without double quote
                    replExpr.replaceableTarget = m.group(2); // Double dollar $${variable.name}, Example: $${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}
                } else { // With double quote
                    replExpr.replaceableTarget = m.group(0); // Double quoted double dollar $${variable.name}, Example: "$${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}"
                }
            }
            replExpr.replaceLookupKey = m.group(5); // Example: default_add_item_to_cart_body.addRegularItemPayload
            replExpr.overwriteJson = m.group(7); // Example: {quantity: 2}
            result.add(replExpr);
        }
        return result;
    }

    static List<InclReplaceableExpr> extractIncludesAndOverwrites(String sourceText) {
        List<InclReplaceableExpr> result = [];
        if (StringUtils.isEmpty(sourceText)) {
            return result;
        }
        if (!sourceText.contains(DataConsts.DIRECTIVE_INCLUDE_TOKEN)) {
            return result;
        }
        Matcher m = RegExps.PATTERN_INCLUDE_WITH_OVERWRITE.matcher(sourceText);
        while (m.find()) {
            //Example:
            //Key: "%include%=/default/add_to_cart_request.json << {location.isZipLocated: false}"
            //Value[0]: /default/add_to_cart_request.json
            //Value[1]: {location.isZipLocated: false}
//            map.put(m.group(0), [m.group(1), m.group(3)]);
            InclReplaceableExpr replExpr = new InclReplaceableExpr();
            if (StringUtils.isEmpty(m.group(3))) {
                //% - Single % to replace all string excluding enclosing double quotes
                replExpr.replaceableTarget = m.group(2); //Example: %include%=/default/add_to_cart_request.json << {location.isZipLocated: false}
            } else {
                //%% - Double % to replace entire thing including double quotes
                replExpr.replaceableTarget = m.group(0); //Example: "%%include%=/default/add_to_cart_request.json << {location.isZipLocated: false}"
            }
            replExpr.replaceLookupKey = m.group(6); //Example: /default/add_to_cart_request.json
            replExpr.overwriteJson = m.group(8); //Example: {location.isZipLocated: false}
            
            //Example:
            //for sourceText: "%%headersafe-include%=/default/add_to_cart_request.json << {location.isZipLocated: false}"
            //m.group(4) = headersafe-
            //m.group(5) = headersafe
            replExpr.preInclude = m.group(5); 
            result.add(replExpr);
        }
        return result;
    }
    
    static String headersafe(String sourceText) {
        if (StringUtils.isEmpty(sourceText)) {
            return sourceText;
        }
        sourceText = sourceText.replace('\"', '\\"');
        sourceText = sourceText.replace('\n', '');
        sourceText = sourceText.replace('\r', '');
        return sourceText;
    }

    static String overwriteJsonWithFlatten(String jsonTarget, String flatOverwriteJson) {
        JsonSlurper jsonSlurper = new JsonSlurper();
        Object targetObj = jsonSlurper.parseText(jsonTarget);
        Object overwriteObj = jsonSlurper.parseText(new JsonParser().parse(flatOverwriteJson).toString());
        if (targetObj instanceof Map && overwriteObj instanceof Map) {
            Map<String, Object> targetMap = (Map<String, Object>) targetObj;
            Map<String, Object> overrideMap = (Map<String, Object>) overwriteObj;
            overrideMap.each { k, v ->
                MiscUtils.setValueByNestedKey(targetMap, k, v);
            };
        }
        return JsonOutput.toJson(targetObj);
    }

    static Object getValueByNestedKey(Object obj, String nestedKey) {
        String[] keys = nestedKey.split("\\.");
        Object propDirectOwner = obj;
        for (int i = 0; i < keys.length; ++i) {
            if (propDirectOwner == null) {
                return null;
            }
            String key = keys[i].trim();
            if (key.endsWith(']')) {
                int inxStart = key.indexOf('[');
                if (inxStart > 0) {
                    String collKey = key.substring(0, inxStart);
                    String indexKey = key.substring(inxStart + 1, key.length() - 1);
                    if (StringUtils.isNumeric(indexKey)) {
                        Integer index = Integer.valueOf(indexKey)
                        propDirectOwner = propDirectOwner[collKey][index];
                    } else {
                        propDirectOwner = propDirectOwner[collKey][indexKey];
                    }
                } else {
                    throw new RuntimeException("Invalid propName: ${key}");
                }
            } else {
                propDirectOwner = propDirectOwner[key];
            }
        }
        return propDirectOwner;
    }

    static void setValueByNestedKey(Object obj, String nestedKey, Object value) {
        String[] keys = nestedKey.split("\\.");
        Object propDirectOwner = getEnsuredParent(obj, keys);
        String key = keys[keys.length - 1].trim();
        if (key.endsWith(']')) {
            int inxStart = key.indexOf('[');
            if (inxStart > 0) {
                String collKey = key.substring(0, inxStart);
                String indexKey = key.substring(inxStart + 1, key.length() - 1);
                Object tmpPropDirectOwner = propDirectOwner[collKey];
                if (tmpPropDirectOwner == null) {
                    propDirectOwner[collKey] = [];
                }
                propDirectOwner = propDirectOwner[collKey];
                if (StringUtils.isNumeric(indexKey)) {
                    Integer index = Integer.valueOf(indexKey);
                    propDirectOwner[index] = value;
                } else {
                    propDirectOwner[indexKey] = value;
                }
            } else {
                throw new RuntimeException("Invalid key: ${key}");
            }
        } else {
            propDirectOwner[key] = value;
        }
    }
    
    private static Object getEnsuredParent(Object obj, String[] keys) {
        Object propDirectOwner = obj;
        for (int i = 0; i < keys.length - 1; ++i) {
            String key = keys[i].trim();
            if (key.endsWith(']')) {
                int inxStart = key.indexOf('[');
                if (inxStart > 0) {
                    String collKey = key.substring(0, inxStart);
                    String indexKey = key.substring(inxStart + 1, key.length() - 1);
                    Object tmpPropDirectOwner = propDirectOwner[collKey];
                    if (tmpPropDirectOwner == null) {
                        propDirectOwner[collKey] = [];
                    }
                    propDirectOwner = propDirectOwner[collKey];
                    if (StringUtils.isNumeric(indexKey)) {
                        Integer index = Integer.valueOf(indexKey);
                        tmpPropDirectOwner = propDirectOwner[index];
                        if (tmpPropDirectOwner == null) {
                            propDirectOwner[index] = [:];
                        }
                        propDirectOwner = propDirectOwner[index];
                    } else {
                        tmpPropDirectOwner = propDirectOwner[indexKey];
                        if (tmpPropDirectOwner == null) {
                            propDirectOwner[indexKey] = [:];
                        }
                        propDirectOwner = propDirectOwner[indexKey];
                    }
                } else {
                    throw new RuntimeException("Invalid key: ${key}");
                }
            } else {
                Object tmpPropDirectOwner = propDirectOwner[key];
                if (tmpPropDirectOwner == null) {
                    propDirectOwner[key] = [:];
                }
                propDirectOwner = propDirectOwner[key];
            }
        }
        return propDirectOwner;
    }
    
    /**
     * Recursively merge in order, if same key exist, the last one replaces the previous one.
     * 
     * @param maps
     * @return
     */
    static Map<String, Object> recursiveMerge(@SuppressWarnings("unchecked") Map<String, Object>... maps) {
        if (maps == null) {
            return null;
        } else if (maps.length == 0) {
            return [:];
        } else if (maps.length == 1) {
            return maps[0];
        } else {
            Map<String, Object> resultMap = [:];
            maps.each { map ->
                map.each { k, v ->
                    resultMap[k] = resultMap[k] instanceof Map ? recursiveMerge(resultMap[k], v) : v;
//                    resultMap.put(k, resultMap.get(k) instanceof Map ? recursiveMerge((Map) resultMap.get(k), v) : v);
                }
            }
            return resultMap;
        }
    }
    
    static void traverse(Map map) {
        if (map == null) {
            return;
        }
        for (Object key : map.keySet()) {
            Object value = map.get(key);
            if (value instanceof Map) {
                traverse((Map) value);
            }
        }
    }

    static Integer asInteger(Object value) {
        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof String) {
            return Integer.valueOf((String) value);
        } else {
            return null;
        }
    }

    static Integer asLong(Object value) {
        if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof String) {
            return Long.valueOf((String) value);
        } else {
            return null;
        }
    }
}
