package izh.services.ddt.dataprovider

import java.lang.reflect.Method
import org.codehaus.jackson.JsonParseException;
import org.codehaus.jackson.map.JsonMappingException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.TestInstance;
import izh.services.ddt.annotation.DataProviderParameter;
import izh.services.ddt.casemodel.TestCase;
import izh.services.ddt.loader.JsonTestDataLoader;
import groovy.transform.PackageScope;
import groovy.util.logging.Log4j;

/**
 * The data provider to load data from given
 * and provide to TestNG test suite in the way required by TestNG.
 *
 * @author yzhu02
 *
 */
@Log4j
class JsonTestDataProvider {

    public static final String PARALLEL_PROVIDER = "getDataParallel"
    public static final String SEQUENTIAL_PROVIDER = "getDataSequential"

    /**
     * The data provider method to provide data in PARALLEL mode
     * @param testMethod
     * @param testSuiteInstance
     */
    @DataProvider(name = PARALLEL_PROVIDER, parallel=true)
    static Object[][] getDataParallel(Method testMethod, @TestInstance Object testSuiteInstance) throws Throwable {
        return getData(testMethod, testSuiteInstance);
    }
    
    /**
     * The data provider method to provide data in PARALLEL mode
     * @param testMethod
     * @param testSuiteInstance
     */
    @DataProvider(name = SEQUENTIAL_PROVIDER, parallel=false)
    static Object[][] getDataSequential(Method testMethod, @TestInstance Object testSuiteInstance) throws Throwable {
        return getData(testMethod, testSuiteInstance);
    }
    
    static Object[][] getData(Method testMethod, @TestInstance Object testSuiteInstance) throws Throwable {
        DataProviderParameter dataProviderParam = testMethod.getAnnotation(DataProviderParameter.class);
        if (dataProviderParam == null) {
            dataProviderParam = testSuiteInstance.getClass().getAnnotation(DataProviderParameter.class);
        }
        if (dataProviderParam == null) {
            throw new RuntimeException("@${DataProviderParameter.class.getSimpleName()} annotation is missing.")
        }
        List<TestCase> testCases = new JsonTestDataLoader().loadTestCases(dataProviderParam, testSuiteInstance);
        return convertTwoDimensionalArray(testCases);
    }

    @PackageScope
    static Object[][] convertTwoDimensionalArray(List<TestCase> testCases)
            throws JsonParseException, JsonMappingException, IOException {
        Object[][] data = new Object[testCases.size()][1];
        for (int i = 0; i < testCases.size(); ++i) {
            data[i] = [testCases[i]];
        }
        return data;
    }
}
