package izh.services.ddt.annotation;

import static java.lang.annotation.ElementType.METHOD;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * The annotation to specify a method in test suite class to be called when test case just loaded from data file before internal variables resolved.
 * @author yzhu02
 */
@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@Target([METHOD])
@interface BeforeLoaded {
}
