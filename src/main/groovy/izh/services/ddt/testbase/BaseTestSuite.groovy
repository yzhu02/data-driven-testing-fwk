package izh.services.ddt.testbase;

import groovy.json.JsonOutput;
import groovy.util.logging.Log4j;
import io.restassured.response.Response;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import izh.commons.ref.Ref;
import izh.commons.ref.RefImpl;
import izh.services.ddt.annotation.ConfigParameter;
import izh.services.ddt.annotation.DataProviderParameter;
import izh.services.ddt.aware.SuiteDataAware;
import izh.services.ddt.casemodel.TestCase;
import izh.services.ddt.caserun.TestCaseExecutor;
import izh.services.ddt.configmodel.ApiModel;
import izh.services.ddt.dataprovider.JsonTestDataProvider
import izh.services.ddt.loader.TestConfigLoader;
import izh.services.ddt.utils.MiscUtils;
import izh.services.ddt.utils.ReflectionUtils;
import io.restassured.RestAssured;

/**
 *
 * @author yzhu02
 */
@Log4j
@ConfigParameter(apiConfigFile = "config/api.json", envLocation = "env", apiPostActionsFile = "config/api_post_actions.json")
abstract class BaseTestSuite implements SuiteDataAware {

    static final String PROXY_HOST_ENV = "proxyHost";
    static final String PROXY_PORT_ENV = "proxyPort";
    
    TestCaseExecutor testCaseExecutor = new TestCaseExecutor()

    protected Map<String, Object> config;
    
    abstract static class Parallel extends BaseTestSuite {
        @Test(enabled = true, dataProviderClass = JsonTestDataProvider.class, dataProvider = JsonTestDataProvider.PARALLEL_PROVIDER)
        @Override
        void runTest(TestCase testCase) throws Exception {
            super.runTest(testCase);
        }
    }
    
    abstract static class Sequential extends BaseTestSuite {
        @Test(enabled = true, dataProviderClass = JsonTestDataProvider.class, dataProvider = JsonTestDataProvider.SEQUENTIAL_PROVIDER)
        @Override
        void runTest(TestCase testCase) throws Exception {
            super.runTest(testCase);
        }
    }

    protected BaseTestSuite() {
        init()
    }

    void init() {
        preInit();
        ConfigParameter ca = ReflectionUtils.findAnnotation(getClass(), ConfigParameter.class);
        if (ca == null) {
            throw new RuntimeException("@${ConfigParameter.class.getSimpleName()} annotation is missing.")
        }
        this.config = new TestConfigLoader().load(ca, this);
        // setup Proxy
        def proxyHost = System.getProperty(PROXY_HOST_ENV)
        def proxyPort = System.getProperty(PROXY_PORT_ENV)
        // RestAssured static base
        if (proxyHost && proxyPort) {
            RestAssured.proxy(proxyHost, proxyPort.toInteger())
        }
        setupSuite();
    }
    
    void preInit() {
    }

    void setupSuite() {
    }

    @Override
    void setSuiteData(Map<String, Object> suiteData) {
        MiscUtils.traverse(suiteData);
        this.config = MiscUtils.recursiveMerge(this.config, suiteData);
    }

    /**
     * This is the entry point of the data driven test.
     * Based on the given config, execute test case within TestCaseExecutor.
     * The actual test suite subclass should override this method with {@link @Test} annotation as example:
     * {@link @Test}(enabled = true, dataProviderClass = JsonTestDataProvider, dataProvider = JsonTestDataProvider.PARALLEL_PROVIDER)
     */
    protected void runTest(TestCase testCase) throws Exception {
        Map<String, Object> session = [:];
        preRunTest(testCase, session);
        testCaseExecutor.execute(testCase, config, session, this);
    }

    protected void preRunTest(TestCase testCase, Map<String, Object> session) {
    }

    /**
     * This method is provided for customized step to call service api based on config via api.json
     * 
     * @param apiName
     * @param requestPayload
     * @param additionalHeaders
     * @param queryParams
     * @param session
     * @return
     */
    protected Response callApi(String apiName,
            Object requestPayload,
            Map<String, String> additionalHeaders,
            Map<String, String> queryParams,
            Map<String, Object> session) {
        
        Ref<ApiModel> apiRef = new RefImpl<>(null, { -> testCaseExecutor.getApiModel(apiName, config, session, this)});
        String requestBodyJsonString = requestPayload instanceof String ? (String) requestPayload : JsonOutput.toJson(requestPayload);
        Map<String, Object> resolvedRequest = [:];
        Response response = testCaseExecutor.callApi(apiRef, requestBodyJsonString, additionalHeaders, queryParams, config, session, resolvedRequest, this);
        return response;
    }
}
