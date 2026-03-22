package izh.services.ddt.caserun

import izh.services.ddt.casemodel.RequestData
import izh.services.ddt.casemodel.TestStep
import izh.services.ddt.configmodel.ApiModel
import io.restassured.response.Response

/**
 * 
 * @author yzhu02
 *
 */
abstract class CustomLineValidator {

    abstract boolean isApplicable(String lineText);
    abstract void validateLine(Object actualValue, String expectedLineText,
        String currPath, Response response, TestStep step, ApiModel api, Object testSuiteInstance);
}
