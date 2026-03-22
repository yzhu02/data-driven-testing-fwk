package izh.services.ddt.configmodel

import java.util.Map;

/**
 * Represents an api detail.
 * 
 * @author yzhu02
 *
 */
class ApiModel {

    /**
     * The base url of an API.
     */
    String baseUrl;
    
    /**
     * The http method of an API.
     */
    String method;
    
    /**
     * The path of an API.
     */
    String path;
    
    /**
     * The complete API endpoint which is in form of baseUrl+path. 
     */
    String endpoint;
    
    /**
     * The predefined headers in json.
     */
    String headersJsonString;
    
    /**
     * The predefined headers in map.
     */
    Map<String, String> headersMap;
    
    /**
     * The contentType for the API, if not specified then by default "application/json" will be used
     */
    String contentType;

    /**
     * The paths of response schema variation
     */
    Map<String, String> responseSchemaPaths;
    
    /**
     * Expressions of predefined pre-actions which will be triggered before api call.
     */
    List<String> preActionExprs;
    
    /**
     * Expressions of predefined post-actions which will be done post api call.
     */
    List<String> postActionExprs;
}
