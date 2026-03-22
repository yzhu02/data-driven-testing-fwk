package izh.services.ddt.caserun

import java.util.List;
import java.util.Map;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import izh.services.ddt.consts.ConfigConsts;
import izh.services.ddt.consts.DataConsts;
import izh.services.ddt.ext.RegistryUtil;
import izh.services.ddt.extracted.FuncExpr;
import izh.services.ddt.utils.MiscUtils;
import izh.services.ddt.utils.ReflectionUtils;
import groovy.util.logging.Log4j;

/**
 * Process given action expression.
 * 
 * @author yzhu02
 *
 */
@Log4j
class DefaultActionExprProcessor implements ActionExprProcessor {

    static final String TO_MAP_COLLECTOR = "toMap";
    static final String DOT_TO_MAP = ".${TO_MAP_COLLECTOR}";
    
    @Override
    void process(List<String> actionExprs, Response response, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        if (CollectionUtils.isEmpty(actionExprs)) {
            return;
        }
        actionExprs.each { processAction(it, response, config, session, testSuiteInstance) };
    }

    protected void processAction(String actionExpr, Response response, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        if (actionExpr == null) {
            return;
        }
        int inx = actionExpr.indexOf(ConfigConsts.SYMBOL_ASSIGN);
        if (inx > 0) {
            if (inx < actionExpr.length() - 1) {
                String key = actionExpr.substring(0, inx).trim();
                String valueToken = actionExpr.substring(inx + 1, actionExpr.length()).trim();
                try {
                    processKeyValueAssignment(key, valueToken, response, config, session, testSuiteInstance);
                } catch (Exception ex) {
                    throw new RuntimeException("Failed to process action ${actionExpr} ", ex);
                }
            } else {
                log.error("Invalid action expression: ${actionExpr}")
            }
        } else {
            try {
                Class<?> clazz = Class.forName(actionExpr);
                Object actionInstance = clazz.newInstance();
                ReflectionUtils.lookupAndInvokeFunc("action", actionInstance, config, session, response);
            } catch (Exception ex) {
//                log.error("Unable to invoke action of ${actionExpr} ", ex);
                throw new RuntimeException("Failed to process action ${actionExpr} ", ex);
            }
        }
    }

    private void processKeyValueAssignment(String key, String valueToken, Response response, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        Object value = null;
        if (valueToken.startsWith(DataConsts.VARIABLE_START)) {
            int inxVarClosing = valueToken.indexOf(DataConsts.VARIABLE_END, DataConsts.VARIABLE_START.length());
            if (inxVarClosing == valueToken.length() - 1) {
                value = resolveVariableValue(valueToken, response, session);
            } else {
                int inxLeftParentheses = valueToken.indexOf('(', inxVarClosing + 1);
                if (StringUtils.equals(DOT_TO_MAP, valueToken.substring(inxVarClosing + 1, inxLeftParentheses))) {
                    int inxRightParentheses = valueToken.indexOf(')', inxLeftParentheses + 1);
                    String mapKeyAndValueName = valueToken.substring(inxLeftParentheses + 1, inxRightParentheses);
                    String variableToken = valueToken.substring(0, inxVarClosing + 1);
                    value = collectToMap(key, variableToken, mapKeyAndValueName, response, session);
                }
            }
        } else if (MiscUtils.isFunc(valueToken)) {
            FuncExpr funcExpr = MiscUtils.extractFuncExpr(valueToken);
            if (funcExpr != null) {
                value = ReflectionUtils.lookupAndInvokeFunc(funcExpr, testSuiteInstance, config, session, RegistryUtil.getVariablesResolver(testSuiteInstance));
            }
        } else if (MiscUtils.isScript(valueToken)) {
            //TODO not implemented yet
        } else {
            value = valueToken;
        }
        if (value != null) {
            SessionAccessHelper sessionHelper = new SessionAccessHelper();
            sessionHelper.saveToSession(session, key, value);
        }
    }
    
    private Object resolveVariableValue(String valueToken, Response response, Map<String, Object> session) {
        Object value = null;
        SessionAccessHelper sessionHelper = new SessionAccessHelper();
        String valPathWrapped = MiscUtils.extractVariable(valueToken, true);
        String valPathStripped = MiscUtils.extractVariable(valPathWrapped, false);
        if (valPathStripped.startsWith("${DataConsts.SESSION_KEY}.")) {
            value = sessionHelper.readFromSession(session, valPathStripped);
        } else {
            String responseBodyPrefix = DataConsts.PATH_RESPONSE_BODY + '.';
            if (valPathStripped.startsWith(responseBodyPrefix)) {
                String valuePath = valPathStripped.substring(responseBodyPrefix.length());
                value = response.jsonPath().get(valuePath);
            } else if (valPathStripped.startsWith(DataConsts.PATH_RESPONSE_BODY)) {
                value = response.getBody();
            } else {
                String responseCookiesPrefix = DataConsts.PATH_RESPONSE_COOKIES + '.';
                if (valPathStripped.startsWith(responseCookiesPrefix)) {
                    String cookieName = valPathStripped.substring(responseCookiesPrefix.length());
                    value = response.cookies.get(cookieName);
                } else {
                    String responseHeadersPrefix = DataConsts.PATH_RESPONSE_HEADERS + '.';
                    if (valPathStripped.startsWith(responseHeadersPrefix)) {
                        String headerName = valPathStripped.substring(responseHeadersPrefix.length());
                        value = response.headers.getValue(headerName);
                    } else {
                        value = response.jsonPath().get(valPathStripped);
                    }
                }
            }
        }
        if (value == null) {
            value = sessionHelper.readFromSession(session, valPathStripped);
        }
        return value;
    }
    
    private Object collectToMap(String sessionKey, String variableToken, String mapKeyAndValueName, Response response, Map<String, Object> session) {
        Object srcValue = resolveVariableValue(variableToken, response, session);
        if (srcValue == null) {
            return null;
        }
        SessionAccessHelper sessionHelper = new SessionAccessHelper();
        Map collectedMap = sessionHelper.readFromSession(session, sessionKey);
        String[] kv = mapKeyAndValueName.split(",");
        if (srcValue instanceof Collection) {
            Collection collection = (Collection) srcValue;
            for (Object elem : collection) {
                String propNameOfKey = kv[0].trim();
                Object key = MiscUtils.getValueByNestedKey(elem, propNameOfKey);
                if (key != null) {
                    String propNameOfValue = kv[1].trim();
                    Object value = MiscUtils.getValueByNestedKey(elem, propNameOfValue);
                    if (value != null) {
                        if (collectedMap == null) {
                            collectedMap = [:];
                        }
                        collectedMap.put(key, value);
                    }
                }
            }
            return collectedMap;
        } else {
            //TODO: not implemented yet
            throw new RuntimeException("'toMap' collector is not supported for type of ${srcValue.getClass()}");
        }
    }
}
