package izh.services.ddt.consts;

/**
 *
 * @author yzhu02
 *
 */
abstract class DataConsts {

    static final String VARIABLE_QUOTE_REPLACEABLE_START = '$${';

    static final String VARIABLE_START = '${';
    static final String VARIABLE_END = '}';

    static final String FUNC_QUOTE_REPLACEABLE_START = '##';

    static final String FUNC_START = '#';
    static final String FUNC_END = '()';
    
    static final String SCRIPT_START = '<%';
    static final String SCRIPT_END = '%>';
    
    static final String MATCHER_PREFIX = '%';
    
    static final String DIRECTIVE_ENCLOSING_SYMBOL = '%';
    static final String DIRECTIVE_INCLUDE_TOKEN = 'include';
    static final String DIRECTIVE_INCL_HEADERSAFE_TOKEN = 'headersafe';
    static final String DIRECTIVE_INCLUDE = DIRECTIVE_ENCLOSING_SYMBOL + DIRECTIVE_INCLUDE_TOKEN + DIRECTIVE_ENCLOSING_SYMBOL;
    
    // In this framework, $value is used to represent the object itself
    static final String BUILT_IN_VALUE = '$value';
    static final String BUILT_IN_REQUEST = '$request';
    static final String BUILT_IN_RESPONSE = '$response';

    static final String FIELD_REQUEST = 'request';
    static final String FIELD_STEPS = 'steps';
    static final String FIELD_EXPECTED_RESPONSE = 'expectedResponse';
    static final String FIELD_STATUS_CODE = 'statusCode';
    static final String FIELD_RESPONSE = 'response';
    static final String FIELD_BODY = 'body';
    static final String PATH_RESPONSE_BODY = FIELD_RESPONSE + '.' + FIELD_BODY;
    static final String COOKIES = "cookies";
    static final String PATH_RESPONSE_COOKIES = FIELD_RESPONSE + '.' + COOKIES;
    static final String HEADERS = "headers";
    static final String PATH_RESPONSE_HEADERS = FIELD_RESPONSE + '.' + HEADERS;

    static final String SESSION_KEY = "session";
    static final String REQUEST_KEY = FIELD_REQUEST;
    static final String RESPONSE_KEY = FIELD_RESPONSE;
    static final String BODY_KEY = FIELD_BODY;
}
