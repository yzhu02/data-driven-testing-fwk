package izh.services.ddt.annotation;

import static java.lang.annotation.ElementType.METHOD;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * The annotation to specify a method in test suite class to act as customized action, for example,
 * to specify customized assertions or setting variable values in variable stores once response is received from service call.
 * @author yzhu02
 */
@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@Target([METHOD])
@interface CustomAssertion {

    /**
     * The unique test case number defined in testing data file.
     */
    String caseId();

    /**
     * The step number defined in testing data file. The number starts from 0.
     */
    int caseStep();
}
