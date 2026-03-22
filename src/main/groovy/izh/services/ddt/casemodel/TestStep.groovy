package izh.services.ddt.casemodel

import java.util.List
import javax.xml.bind.annotation.XmlTransient

/**
 * Represents a testing step within a test case.
 * A testing step defines which api defined in api config to look up for api details or which customized step function defined in test suite to call,
 * additional request headers, request body, query params, expected response for assertions, whether to perform response schema validation, etc.
 *
 * @author yzhu02
 *
 */
class TestStep {

    /**
     * Use "${apiName}" to refer to the api defined in api config file.
     */
    String apiName
    
    /**
     * Alternatively you can provide customized step by enclosed function name defined in test suite class to represent this step.
     * For example, "#prepareCart()".
     */
    String stepName
    
    /**
     * Specify request details.
     */
    RequestData request

    /**
     * Specify expected response to tell what and how to perform assertions.
     */
    Map<String, Object> expectedResponse

    /**
     * Specify expected response to tell what and how to perform assertions.
     */
    @XmlTransient
    String expectedResponseBodyJsonString

    /**
     * Indicate whether perform response schema validation
     */
    String validateResponseSchema
    
    /**
     * Alternatively you can provide customized action post-step to save/get session data.
     */
    List<String> postActions

    /**
     * Alternatively you can provide customized action pre-step to save/get session data.
     */
    List<String> preActions
}
