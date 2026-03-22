package izh.services.ddt.annotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * This is annotate on an actual test suite class to specify where to look up
 * data file, and the testing running environment as optional.
 *
 * @author yzhu02
 *
 */
@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@Target([TYPE, METHOD])
@interface DataProviderParameter {

    /**
     * To specify the path of the test suite data file in json.
     *
     * @return
     */
    String dataFile() default "";
    
    /**
     * To specify the multiple paths of test suite data files in json.
     * @return
     */
    String[] dataFiles() default [];
    
    /**
     * To specify how many times to repeat the data file(s) specified by 'dataFile' or 'dataFiles'.
     * Typically it helps to load multiple/many test cases by simply repeating the test cases without having to define new test data separately. 
     * @return
     */
    int repeatTimes() default 1;

    /**
     * The list of groups all test data provided by "dataFile" belong to.
     * @return
     */
    public String[] groups() default [];

    /**
     * To specify which test case numbers to be enabled.
     * If not specified, all test cases are enabled.
     */
    String enabledTestCases() default "";
    
    /**
     * To specify which test case numbers to be disabled.
     * If not specified, all test cases are enabled.
     */
    String disabledTestCases() default "";
    
    boolean enabled() default true;
}
