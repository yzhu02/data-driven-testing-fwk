package izh.services.ddt.annotation;

import static java.lang.annotation.ElementType.TYPE;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * This is to annotate on BaseTestSuite to specify where to look up
 * api config, env location and predefined api post actions.
 * <p>
 * The api config json file specified via "apiConfigFile" attribute looks like:
 * <pre>
 * {
 *   "cartService": {
 *     "baseUrl": "${cartService.baseUrl}",
 *     "headers": "${cartService.headers}",
 *     "createCart": {
 *       "method": "POST",
 *       "path": "/v3/cart",
 *       "responseSchemaPath": "schema/emptyCartSchema.json"
 *     },
 *     "addItems": {
 *       "method": "POST",
 *       "path": "/v3/cart/${cartId}/items",
 *       "responseSchemaPath": "schema/cartSchema.json"
 *     }
 *   }
 * }
 * </pre>
 * In runtime, the variables enclosed in ${} will be replaced by values defined in effective env file or the values from the map dynamically set in runtime.
 * <p>
 * The env config file of "${envLocation}/${testEnv}.json" (where "envLocation" is specified via "envLocation" attribute and "testEnv" is per VM argument) looks like:
 * <pre>
 * {
 *   "cartService": {
 *     "baseUrl": "http://cartservice-app.p-ebf.services.w5t.com/cart-service-app",
 *     "headers": {
 *       "W_CONSUMER.ID": "6d05a765-6e16-424f-bfc0-cbafe173a8ce",
 *       "W_SVC.NAME": "cart-service-app",
 *       "W_SVC.ENV": "prod-ebf",
 *       "W_SVC.VERSION": "1.0.0",
 *       "W_TENANT_ID": "0",
 *       "W_VERTICAL_ID": "0"
 *     }
 *   }
 * }
 * </pre>
 * 
 * <p>
 * 'apiPreActionsFile' specify a json file to define built-in pre-actions before an API gets called.
 * 
 * <p>
 * 'apiPostActionsFile' specify a json file to define built-in post-actions once an API call is done.
 * For example, to set "cartId" variable to be used in subsequent steps wherever referenced as ${cartId}.
 * An example will look like:
 * <pre>
 * {
 *   "cartService": {
 *     "createCart": {
 *       "actions": [
 *         "cartId=${response.body.cart.id}"
 *       ]
 *     },
 *     "addItems": {
 *       "actions": [
 *         "offerId=${response.body.items[0].offerId}",
 *         "itemId=${response.body.items[0].id}"
 *       ]
 *     }
 *   }
 * }
 * </pre>
 *
 * @author yzhu02
 *
 */
@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@Target([TYPE])
@interface ConfigParameter {

    String apiConfigFile();

    String envLocation();

    String apiPreActionsFile() default "";
    
    String apiPostActionsFile() default "";
}
