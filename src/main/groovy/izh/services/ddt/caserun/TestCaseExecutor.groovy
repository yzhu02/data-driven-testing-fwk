package izh.services.ddt.caserun;

import java.lang.reflect.Method;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.JsonParseException;
import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.type.TypeReference;
import izh.commons.ref.Ref;
import izh.commons.ref.RefImpl;
import izh.services.ddt.annotation.CustomAssertion;
import izh.services.ddt.casemodel.TestCase;
import izh.services.ddt.casemodel.TestStep;
import izh.services.ddt.configmodel.ApiModel;
import izh.services.ddt.consts.ConfigConsts;
import izh.services.ddt.consts.DataConsts;
import izh.services.ddt.ext.RegistryUtil;
import izh.services.ddt.extracted.FuncExpr;
import izh.services.ddt.mapper.JsonMappers;
import izh.services.ddt.utils.MiscUtils;
import izh.services.ddt.utils.ReflectionUtils;
import groovy.json.JsonSlurper
import groovy.util.logging.Log4j;
import io.restassured.response.Response;

/**
 * Execute for a user defined test case by executing the defined steps in order.
 * Within each step, you can do either API call or Custom defined action.
 * Towards the end of step, performs assertions and set necessary variables to session for reusable in subsequent steps.
 * 
 * @author yzhu02
 *
 */
@Log4j
class TestCaseExecutor {

    ApiConfigParser apiConfigParser = new ApiConfigParser();
    ResponseValidator responseValidator = new ResponseValidator();

    /**
     * Execute for a user defined test case by executing the defined steps in order.
     * Within each step, it calls service api, performs assertions and set necessary variables to be available in subsequent steps.
     * 
     * @param testCase
     * @param config
     * @param session - Object map passing through step to next step
     * @param testSuiteInstance
     * @throws Exception
     */
    void execute(TestCase testCase, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) throws Exception {
        if (!testCase || !testCase.steps) {
            return;
        }
        Map<String, Method> customAssertionMethods = inspectCustomAssertionsMethods(testSuiteInstance);
        testCase.steps.eachWithIndex { step, idx ->
            executeStep(step, config, session, customAssertionMethods.get(makeCaseStepKey(testCase.caseId, idx)), testCase.caseId, idx, testSuiteInstance);
        };
    }

    /**
     * Customized assertions or setting variables values can be done in any public method defined
     * in test suite class with {@link CustomAssertion} annotation.
     * @param testSuiteInstance
     */
    private Map<String, Method> inspectCustomAssertionsMethods(Object testSuiteInstance) {
        Map<String, Method> result = [:];
        Method[] methods = testSuiteInstance.getClass().getMethods();
        if (methods == null || methods.length == 0) {
            return result;
        }
        for (Method m : methods) {
            CustomAssertion customAssertion = m.getAnnotation(CustomAssertion.class);
            if (customAssertion != null) {
                result.put(makeCaseStepKey(customAssertion.caseId(), customAssertion.caseStep()), m);
            }
        }
        return result;
    }
    
    private String makeCaseStepKey(String caseId, int stepInx) {
        return "case-${caseId}.steps[${stepInx}]";
    }

    /**
     * Execute a testing step.
     * It calls service api, performs assertions and set necessary variables to be available in subsequent steps.
     * 
     * @param step
     * @param config
     * @param session
     * @param customAssertionMethod
     * @param caseId
     * @param stepIndex
     * @param testSuiteInstance
     * @throws JsonParseException
     * @throws JsonMappingException
     * @throws IOException
     */
    private void executeStep(TestStep step, Map<String, Object> config, Map<String, Object> session,
                             Method customAssertionMethod, String caseId, int stepIndex, Object testSuiteInstance) throws JsonParseException, JsonMappingException, IOException {
        if (step == null) {
            return;
        }
        if (StringUtils.isNotEmpty(step.apiName)) {
            executeStepApi(step, config, session, customAssertionMethod, caseId, stepIndex, testSuiteInstance);
        } else if (StringUtils.isNotEmpty(step.stepName)) {
            executeCustomStep(step, config, session, testSuiteInstance);
        } else {
            throw new RuntimeException("Missing apiName or stepName for ${caseId}");
        }
    }

    /**
     * Execute a testing step defined by "apiName" which using "${}" variable to reference api detail defined in api config file.
     * For example: {"apiName": "${cartService.createCart}"}
     * 
     * @param step
     * @param config
     * @param session
     * @param customAssertionMethod
     * @param caseId
     * @param stepIndex
     * @param testSuiteInstance
     * @throws JsonParseException
     * @throws JsonMappingException
     * @throws IOException
     */
    private void executeStepApi(TestStep step, Map<String, Object> config, Map<String, Object> session,
        Method customAssertionMethod, String caseId, int stepIndex, Object testSuiteInstance) throws JsonParseException, JsonMappingException, IOException {
        
        String requestBodyJsonString = null;
        Map<String, String> additionalHeaders = null;
        Map<String, String> queryParams = null;
        if (step.request != null) {
            requestBodyJsonString = step.request.bodyJsonString;
            additionalHeaders = step.request.headers;
            queryParams = step.request.queryParams;
        }
        ActionExprProcessor actionExprProcessor = RegistryUtil.getActionExprProcessor(testSuiteInstance);
        if (CollectionUtils.isNotEmpty(step.preActions)) {
            actionExprProcessor.process(step.preActions, null, config, session, testSuiteInstance);
        }
        Ref<ApiModel> apiRef = new RefImpl<>(null, { -> getApiModel(step.apiName, config, session, testSuiteInstance)});
        Map<String, Object> resolvedRequest = [:];
        Response response = callApi(apiRef, requestBodyJsonString, additionalHeaders, queryParams, config, session, resolvedRequest, testSuiteInstance);
        if (CollectionUtils.isNotEmpty(step.postActions)) {
            if (response.statusCode >= javax.ws.rs.core.Response.Status.OK.statusCode && response.statusCode < javax.ws.rs.core.Response.Status.BAD_REQUEST.statusCode) {
                actionExprProcessor.process(step.postActions, response, config, session, testSuiteInstance);
            }
        }
        if (step.expectedResponseBodyJsonString != null) {
            step.expectedResponseBodyJsonString = RegistryUtil.getVariablesResolver(testSuiteInstance).resolve(step.expectedResponseBodyJsonString, config, session, resolvedRequest, testSuiteInstance);
            if (step.expectedResponseBodyJsonString.contains(DataConsts.VARIABLE_START)) {
                throw new RuntimeException("variable not resolved: ${step.expectedResponseBodyJsonString}");
            }
        }
        responseValidator.validate(response, step, apiRef.get(), session, caseId, stepIndex, resolvedRequest, testSuiteInstance);
        invokeAnnotatedCustomAssertion(response, customAssertionMethod, session, testSuiteInstance); //customized assertions or to set variables values
    }
    
    ApiModel getApiModel(String apiName, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        if (MiscUtils.isVariable(apiName)) {
            apiName = MiscUtils.extractVariable(apiName, false);
        }
        ApiModel api = apiConfigParser.parse(apiName, config, session, testSuiteInstance);
        if (api == null) {
            throw new RuntimeException("No api of ${apiName} defined.");
        }
        return api;
    }

    Response callApi(Ref<ApiModel> apiRef,
        String requestBodyJsonString,
        Map<String, String> additionalHeaders,
        Map<String, String> queryParams,
        Map<String, Object> config,
        Map<String, Object> session,
        Map<String, Object> resolvedRequest,
        Object testSuiteInstance) {

        VariablesResolver variablesResolver = RegistryUtil.getVariablesResolver(testSuiteInstance);
        
        ApiModel api = apiRef.get();
        if (api.endpoint.contains(DataConsts.VARIABLE_START)) {
            throw new RuntimeException("variable not resolved in endpoint: ${api.endpoint}");
        }
        
        if (StringUtils.isNotEmpty(requestBodyJsonString)) {
            requestBodyJsonString = variablesResolver.resolve(requestBodyJsonString, config, session, resolvedRequest, testSuiteInstance);
        }
        if (StringUtils.contains(requestBodyJsonString, DataConsts.VARIABLE_START)) {
            throw new RuntimeException("variable not resolved in request body: ${requestBodyJsonString}");
        }
        
        Map<String, String> headers = mergeHeaders(api.headersJsonString, additionalHeaders);
        if (headers != null) {
            for (Map.Entry<String, String> entry in headers) {
                entry.setValue(variablesResolver.resolve(entry.value, null, session, resolvedRequest, testSuiteInstance));
            }
            if (StringUtils.contains(headers.toString(), DataConsts.VARIABLE_START)) {
                throw new RuntimeException("variable not resolved in request headers: ${headers}");
            }
        }
        
        if (queryParams != null) {
            for (Map.Entry<String, String> entry in queryParams) {
                entry.setValue(variablesResolver.resolve(entry.value, null, session, resolvedRequest, testSuiteInstance));
            }
            if (StringUtils.contains(queryParams.toString(), DataConsts.VARIABLE_START)) {
                throw new RuntimeException("variable not resolved in query params: ${headers}");
            }
        }
        
        ActionExprProcessor actionExprProcessor = RegistryUtil.getActionExprProcessor(testSuiteInstance);
        if (CollectionUtils.isNotEmpty(api.preActionExprs)) {
            actionExprProcessor.process(api.preActionExprs, null, config, session, testSuiteInstance);
        }
        Integer connTimeout = null, soTimeout = null;
        if (config != null) {
            connTimeout = MiscUtils.asInteger(config.get(ConfigConsts.CONNECTION_TIMEOUT));
            soTimeout = MiscUtils.asInteger(config.get(ConfigConsts.SOCKET_TIMEOUT));
        }
        Response response = RestAssuredSupport.instance().getResponse(api.method, api.endpoint,
            headers, queryParams, requestBodyJsonString, api.contentType, connTimeout, soTimeout, testSuiteInstance);
        if (response.statusCode >= javax.ws.rs.core.Response.Status.OK.statusCode && response.statusCode < javax.ws.rs.core.Response.Status.BAD_REQUEST.statusCode) {
            actionExprProcessor.process(api.postActionExprs, response, config, session, testSuiteInstance);
        }
        if (MapUtils.isNotEmpty(headers)) {
            resolvedRequest.put(DataConsts.HEADERS, headers);
        }
        if (StringUtils.isNotEmpty(requestBodyJsonString)) {
//            resolvedRequest.putAll(new JsonSlurper().parseText(requestBodyJsonString));
            resolvedRequest.put(DataConsts.BODY_KEY, new JsonSlurper().parseText(requestBodyJsonString));
            resolvedRequest.put('resolvedRequestBody', requestBodyJsonString);
        }
        if (MapUtils.isNotEmpty(queryParams)) {
            resolvedRequest.put('queryParams', queryParams);
        }
        return response;
    }

     /**
     * Execute a customized testing step by calling a method defined in test suite class, the method name is with "#" or "##" prefixed and referenced by "stepName". 
     * For example: {"stepName": "#cartService.parepareCart()"}
     * 
     * @param step
     * @param config
     * @param session
     * @param testSuiteInstance
     * @throws JsonParseException
     * @throws JsonMappingException
     * @throws IOException
     */
    private void executeCustomStep(TestStep step, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance)
    throws JsonParseException, JsonMappingException, IOException {
        if (StringUtils.isEmpty(step.stepName)) {
            return;
        }
        String assignToVarName = null;
        String[] assignToVarNames = null;
        String funcExprSourceText = step.stepName;
        int inx = funcExprSourceText.indexOf(ConfigConsts.SYMBOL_ASSIGN);
        if (inx > 0) {
            String key = funcExprSourceText.substring(0, inx);
            assignToVarNames =  MiscUtils.extractStringArray(key, true);
            if (assignToVarNames == null) {
                assignToVarName = key;
            }
            funcExprSourceText = funcExprSourceText.substring(inx + 1, funcExprSourceText.length());
        }
        FuncExpr funcExpr = MiscUtils.extractFuncExpr(funcExprSourceText);
        if (funcExpr == null) {
            return;
        }
        Object funcResult = ReflectionUtils.lookupAndInvokeFunc(funcExpr, testSuiteInstance, config, session, RegistryUtil.getVariablesResolver(testSuiteInstance));
        if (funcResult != null) {
            SessionAccessHelper sessionHelper = new SessionAccessHelper();
            if (assignToVarNames != null) {
                Object[] resultAsArray = (Object[]) funcResult;
                for (int i = 0; i< assignToVarNames.length; ++i) {
                    sessionHelper.saveToSession(session, assignToVarNames[i], resultAsArray[i]);
                }
            } else if (assignToVarName != null) {
                sessionHelper.saveToSession(session, assignToVarName, funcResult);
            }
        }
    }
    
    private Map<String, String> mergeHeaders(String headersJsonStr, Map<String, String> additionalHeaders) {
        Map<String, String> headers = [:];
        if (StringUtils.isNotEmpty(headersJsonStr)) {
            headers = JsonMappers.getJsonMapper().readValue(headersJsonStr, new TypeReference<Map<String, String>>() {});
        }
        if (additionalHeaders != null && additionalHeaders.size() > 0) {
            headers.putAll(additionalHeaders);
        }
        return headers;
    }

    /**
     * Customized assertions or setting variables values can be done in any public method defined in test suite class with {@link CustomAssertion} annotation.
     * 
     * @param response
     * @param customAssertionMethod
     * @param session
     * @param testSuiteInstance
     */
    private void invokeAnnotatedCustomAssertion(Response response, Method stepPostActionMethod, Map<String, Object> session, Object testSuiteInstance) {
        if (stepPostActionMethod == null) {
            return;
        }
        Class<?>[] paramTypes = stepPostActionMethod.getParameterTypes();
        if (paramTypes.length == 2 && paramTypes[0] == Response.class && paramTypes[1] == Map.class) {
            stepPostActionMethod.invoke(testSuiteInstance, response, session);
        } else if (paramTypes.length == 1 && paramTypes[0] == Response.class) {
            stepPostActionMethod.invoke(testSuiteInstance, response);
        }
    }
}
