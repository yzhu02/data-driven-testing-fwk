package izh.services.ddt.caserun

import io.restassured.response.Response

/**
 * 
 * @author yzhu02
 *
 */
interface ActionExprProcessor {

    void process(List<String> actionExprs, Response response, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance);
}
