package izh.services.ddt.caserun;

import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import izh.services.ddt.configmodel.ApiModel;
import izh.services.ddt.consts.ConfigConsts;
import izh.services.ddt.ext.RegistryUtil;
import izh.services.ddt.utils.MiscUtils;
import groovy.json.JsonOutput;
import groovy.util.logging.Log4j

/**
 * Parse to ApiModel from passed Config object (which loaded and merged from api config file and env config file) with given variable provider. 
 * 
 * @author yzhu02
 *
 */
@Log4j
class ApiConfigParser {

    /**
     * Parse to ApiModel from passed Config object (which loaded and merged from api config file and env config file) with given variable provider.
     *
     * @param apiName specify which api defined in api config file to parse
     * @param config the source of the merged config object
     * @param session the variables stores during runtime
     * @param testSuiteInstance the test suite instance where it is running on
     * 
     * @return
     */
    ApiModel parse(String apiName, Map<String, Object> config, Map<String, Object> session, Object testSuiteInstance) {
        if (StringUtils.isEmpty(apiName)) {
            log.error("null 'api' passed")
            return null;
        }
        if (config == null) {
            log.error("'config' is null")
            return null;
        }
        ApiModel apiModel = new ApiModel();
        String servicePath = MiscUtils.getParentPath(apiName);
        Map<String, Object> svcConfig = config.get(servicePath);
        apiModel.baseUrl = svcConfig.get(ConfigConsts.BASE_URL);
        apiModel.headersMap = svcConfig.get(ConfigConsts.HEADERS);
        apiModel.headersJsonString = JsonOutput.toJson(apiModel.headersMap);
        
        Map<String, String> apiConfig = MiscUtils.getValueByNestedKey(config, apiName);
        apiModel.method = apiConfig.get(ConfigConsts.METHOD);
        apiModel.path = RegistryUtil.getVariablesResolver(testSuiteInstance).resolve(apiConfig.get(ConfigConsts.PATH).toString(), config, session, null, testSuiteInstance);
        apiModel.endpoint = MiscUtils.makeUrl(apiModel.baseUrl, apiModel.path);
        apiModel.contentType = apiConfig.get(ConfigConsts.CONTENT_TYPE);
        String responseSchemaPath = apiConfig.get(ConfigConsts.RESPONSE_SCHEMA_PATH);
        Map<String, String> responseSchemaPaths = apiConfig.get(ConfigConsts.RESPONSE_SCHEMA_PATHS);
        if (StringUtils.isNotEmpty(responseSchemaPath) || MapUtils.isNotEmpty(responseSchemaPaths)) {
            apiModel.responseSchemaPaths = [:]
            if (MapUtils.isNotEmpty(responseSchemaPaths)) {
                apiModel.responseSchemaPaths.putAll(responseSchemaPaths)
            }
            if (StringUtils.isNotEmpty(responseSchemaPath)) {
                apiModel.responseSchemaPaths.put(ConfigConsts.DEFAULT, responseSchemaPath)
            }
        }
        apiModel.preActionExprs = apiConfig.get(ConfigConsts.PRE_ACTIONS);
        apiModel.postActionExprs = apiConfig.get(ConfigConsts.POST_ACTIONS);
        return apiModel;
    }
}
