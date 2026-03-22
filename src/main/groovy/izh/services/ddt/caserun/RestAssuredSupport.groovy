package izh.services.ddt.caserun;

import izh.services.ddt.ext.RegistryUtil;
import izh.services.ddt.utils.JsonXmlConverter
import javax.ws.rs.HttpMethod;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.http.params.CoreConnectionPNames;

/**
 * Utility to make REST API call through RestAssured and return ResetAssured Response. 
 * 
 * @author yzhu02
 *
 */
class RestAssuredSupport {

    static RestAssuredSupport INSTANCE = new RestAssuredSupport();
    
    private RestAssuredSupport() {
        RestAssured.useRelaxedHTTPSValidation("TLS");
    }

    static RestAssuredSupport instance() {
        return INSTANCE;
    }
    
    Response getResponse(String method, String endpoint,
        Map<String, String> headers,
        Map<String, String> queryParams,
        Object requestBody,
        String contentTypeStr) {
        return getResponse(method, endpoint, headers, queryParams, requestBody, contentTypeStr, null);
    }
    
    Response getResponse(String method, String endpoint,
        Map<String, String> headers,
        Map<String, String> queryParams,
        Object requestBody,
        String contentTypeStr,
        Object testSuiteInstance) {
        return getResponse(method, endpoint, headers, queryParams, requestBody, contentTypeStr, null, null, null);
    }

    /**
     *
     * @param method the http method to make the call
     * @param endpoint the service endpoint to make the call
     * @param headers the http headers to make the call
     * @param queryParams the query parameters to make the call
     * @param requestBody the request body as json string or as object
     * @param contentTypeStr the content type, can be 'application/json', 'application/xml', 'json' or 'xml', by default it will be json if not specified
     * @param connectionTimeout the timeout in milliseconds until a connection is established
     * @param socketTimeout the timeout in milliseconds for waiting for data or, put differently, a maximum period inactivity between two consecutive data packets
     * @param testSuiteInstance the instance of where the test suite is called
     * @return
     */
    Response getResponse(String method, String endpoint,
        Map<String, String> headers,
        Map<String, String> queryParams,
        Object requestBody,
        String contentTypeStr,
        Integer connectionTimeout,
        Integer socketTimeout,
        Object testSuiteInstance) {

        queryParams = queryParams ?: [:];
        ContentType contentType = ContentType.JSON;
        if (contentTypeStr != null && contentTypeStr.trim().toLowerCase().contains('xml')) {
            contentType = ContentType.XML;
        }
        RequestSpecification restSpec = RestAssured.given();
        if (connectionTimeout != null || socketTimeout != null) {
            HttpClientConfig httpClientConfig = HttpClientConfig.httpClientConfig();
            if (connectionTimeout != null) {
                httpClientConfig.setParam(CoreConnectionPNames.CONNECTION_TIMEOUT, connectionTimeout);
            }
            if (socketTimeout != null) {
                httpClientConfig.setParam(CoreConnectionPNames.SO_TIMEOUT, socketTimeout);
            }
            restSpec = restSpec.config(RestAssured.config().httpClient(httpClientConfig));
        }
        Response response = null;
        if (HttpMethod.GET.equals(method)) {
            response = restSpec.headers(headers).queryParams(queryParams).contentType(contentType).get(endpoint);
        } else if (HttpMethod.POST.equals(method)) {
            if (requestBody instanceof String && contentType == ContentType.XML) {
                requestBody = RegistryUtil.getJsonXmlConverter(testSuiteInstance).jsonToXml(requestBody);
            }
            response = restSpec.headers(headers).queryParams(queryParams).contentType(contentType).body(requestBody).post(endpoint);
        } else if (HttpMethod.PUT.equals(method)) {
            if (requestBody instanceof String && contentType == ContentType.XML) {
                requestBody = RegistryUtil.getJsonXmlConverter(testSuiteInstance).jsonToXml(requestBody);
            }
            response = restSpec.headers(headers).queryParams(queryParams).contentType(contentType).body(requestBody).put(endpoint);
        } else if (HttpMethod.DELETE.equals(method)) {
            response = restSpec.headers(headers).queryParams(queryParams).contentType(contentType).delete(endpoint);
        }
        return response;
    }

}
