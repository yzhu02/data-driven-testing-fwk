package izh.services.ddt.loader

import java.util.Map
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import org.apache.commons.lang3.StringUtils;
import izh.services.ddt.annotation.ConfigParameter;
import izh.services.ddt.consts.ConfigConsts;
import izh.services.ddt.consts.EnvConsts;
import izh.services.ddt.utils.MiscUtils;
import groovy.json.JsonSlurper;
import groovy.util.logging.Log4j;

/**
 * Load configuration merged and resolved from api config and env config per given @ConfigParameter annotation.
 * @author yzhu02
 */
@Log4j
class TestConfigLoader {

    /**
     * Load configuration merged and resolved from api config and env config per given @ConfigParameter annotation.
     * @param ca
     */
    Map<String, Object> load(ConfigParameter ca, Object testSuiteInstance) {
        if (StringUtils.isEmpty(ca.apiConfigFile())) {
            throw new RuntimeException("apiConfigFile is missing on ${ca.getClass().getSimpleName()}");
        }
        if (StringUtils.isEmpty(ca.envLocation())) {
            throw new RuntimeException("envLocation is missing on ${ca.getClass().getSimpleName()}");
        }

        //        String testEnv = System.getProperty(EnvConsts.KEY_TEST_ENV) ?: EnvConsts.VAL_DEFAULT_ENV;
        String testEnv = System.getProperty(EnvConsts.KEY_TEST_ENV);
        if (StringUtils.isEmpty(testEnv)) {
            throw new RuntimeException("System property '${EnvConsts.KEY_TEST_ENV}' is missing. ");
        }

        ContentLoader loader = new ContentLoader();
        JsonSlurper jsonSlurper = new JsonSlurper();
        Map<String, Object> apiConfig = jsonSlurper.parse(loader.getResourceAsStream(ca.apiConfigFile(), testSuiteInstance));
        log.info("api config is loaded from ${ca.apiConfigFile()}");
        
        Map<String, Object> envConfig = jsonSlurper.parse(loader.getResourceAsStream(ca.envLocation() + File.separator + testEnv + ".json", testSuiteInstance));
        log.info("env config is loaded from ${ca.envLocation()}" + File.separator + testEnv);

        Map<String, Object> resolved = MiscUtils.recursiveMerge(apiConfig, envConfig);
        String[] includedJsonFiles = null;
        try {
            includedJsonFiles = (String[]) resolved.get(ConfigConsts.KEY_INCLUDE);
        } catch (Exception ex) {}
        if (includedJsonFiles != null && includedJsonFiles.length > 0) {
            for (String includedJsonFile : includedJsonFiles) {
                Map<String, Object> included = jsonSlurper.parse(loader.getResourceAsStream(includedJsonFile, testSuiteInstance));
                resolved = MiscUtils.recursiveMerge(resolved, included);
            }
        }
        if (StringUtils.isNotEmpty(ca.apiPreActionsFile())) {
            InputStream apiPreActionsResource = loader.getResourceAsStream(ca.apiPreActionsFile(), testSuiteInstance);
            if (apiPreActionsResource == null) {
                log.warn("Resource at ${ca.apiPreActionsFile()} is missing. ");
            } else {
                Map<String, Object> apiPreActionsConfig = jsonSlurper.parse(apiPreActionsResource);
                resolved = MiscUtils.recursiveMerge(resolved, apiPreActionsConfig);
            }
        }
        if (StringUtils.isNotEmpty(ca.apiPostActionsFile())) {
            InputStream apiPostActionsResource = loader.getResourceAsStream(ca.apiPostActionsFile(), testSuiteInstance);
            if (apiPostActionsResource == null) {
                log.warn("Resource at ${ca.apiPostActionsFile()} is missing. ");
            } else {
                Map<String, Object> apiPostActionsConfig = jsonSlurper.parse(apiPostActionsResource);
                resolved = MiscUtils.recursiveMerge(resolved, apiPostActionsConfig);
            }
        }
        MiscUtils.traverse(resolved);
        return resolved;
    }

}
