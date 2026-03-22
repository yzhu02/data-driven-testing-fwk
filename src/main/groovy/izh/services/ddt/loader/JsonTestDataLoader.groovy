package izh.services.ddt.loader;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.stream.Collectors;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.codehaus.jackson.type.TypeReference;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import izh.services.ddt.annotation.BeforeLoaded;
import izh.services.ddt.annotation.DataProviderParameter;
import izh.services.ddt.aware.SuiteDataAware;
import izh.services.ddt.casemodel.TestCase;
import izh.services.ddt.casemodel.TestStep;
import izh.services.ddt.casemodel.TestSuite;
import izh.services.ddt.consts.ConfigConsts;
import izh.services.ddt.consts.DataConsts;
import izh.services.ddt.consts.EnvConsts;
import izh.services.ddt.ext.RegistryUtil;
import izh.services.ddt.extracted.InclReplaceableExpr
import izh.services.ddt.extracted.ReplaceableExpr;
import izh.services.ddt.mapper.JsonMappers;
import izh.services.ddt.utils.MiscUtils;
import izh.services.ddt.utils.ReflectionUtils;
import groovy.json.JsonSlurper;
import groovy.util.logging.Log4j;

/**
 * Load Array of TestCase from json file which is defined in @DataProviderParameter annotation
 * @author yzhu02
 */
@Log4j
class JsonTestDataLoader {

    /**
     * Load List of TestCaseData per given @DataProviderParameter annotation on target test suite.
     * 
     * @param dataProviderParameter
     * @return
     * @throws IOException
     */
    List<TestCase> loadTestCases(DataProviderParameter dataProviderParam, Object testSuiteInstance) throws IOException {
        if (dataProviderParam.enabled() == false) {
            log.info("None of test cases are loaded as 'enabled=false' for test suite ${testSuiteInstance.class.getSimpleName()} ");
            return [];
        }
        if (StringUtils.isEmpty(dataProviderParam.dataFile()) && ArrayUtils.isEmpty(dataProviderParam.dataFiles())) {
            throw new RuntimeException("'dataFile' or 'dataFiles' is missing on @${DataProviderParameter.class.getSimpleName()} annotation.")
        }
        if (ArrayUtils.isNotEmpty(dataProviderParam.groups())) {
            String testGroupsPropVal = System.getProperty(EnvConsts.KEY_TEST_GROUPS) ?: null;
            if (testGroupsPropVal != null) {
                String[] runningTestGroups = testGroupsPropVal.split(",");
                if (!MiscUtils.containsAny(dataProviderParam.groups(), runningTestGroups)) {
                    log.info("0 test case loaded from ${dataProviderParam.dataFile()} ${dataProviderParam.dataFiles()} with ${EnvConsts.KEY_TEST_GROUPS} of ${testGroupsPropVal} ")
                    return [];
                }
            }
        }
        TestSuite suiteModel = loadTestSuite(dataProviderParam, testSuiteInstance);
        if (CollectionUtils.isEmpty(suiteModel.cases)) {
            log.info("0 test case loaded from ${dataProviderParam.dataFile()} ${dataProviderParam.dataFiles()} with ${EnvConsts.KEY_TEST_GROUPS} of ${testGroupsPropVal} ")
            return [];
        }
        List<TestCase> resultCases = suiteModel.cases;
        if (StringUtils.isNotEmpty(dataProviderParam.enabledTestCases())) {
            List<String> enabledCaseIds = Arrays.asList(dataProviderParam.enabledTestCases().split(","));
            if (CollectionUtils.isNotEmpty(enabledCaseIds)) {
                resultCases = resultCases.stream().filter({tc -> enabledCaseIds.contains(tc.caseId)}).collect(Collectors.toList());
                log.info("With 'enabledTestCases' specified, the filtered ${resultCases.size()} test cases are loaded. ");
            }
        }
        if (StringUtils.isNotEmpty(dataProviderParam.disabledTestCases())) {
            List<String> disabledCaseIds = Arrays.asList(dataProviderParam.disabledTestCases().split(","));
            if (CollectionUtils.isNotEmpty(disabledCaseIds)) {
                resultCases = resultCases.stream().filter({tc -> !disabledCaseIds.contains(tc.caseId)}).collect(Collectors.toList());
                log.info("With 'disabledTestCases' specified, the filtered ${resultCases.size()} test cases are loaded. ");
            }
        }
        if (resultCases.size() > 0 && dataProviderParam.repeatTimes() > 1) {
            List<TestCase> repeatedCases = new ArrayList<>(resultCases.size() * dataProviderParam.repeatTimes());
            for (int i=0; i<dataProviderParam.repeatTimes(); ++i) {
                repeatedCases.addAll(resultCases);
            }
            resultCases = repeatedCases;
            log.info("With repeatTimes=${dataProviderParam.repeatTimes()}, totally ${resultCases.size()} test cases are loaded. ");
        }
        return resultCases;
    }
    
    TestSuite loadTestSuite(DataProviderParameter dataProviderParam, Object testSuiteInstance) {
        TestSuite suiteModel = null;
        if (StringUtils.isNotEmpty(dataProviderParam.dataFile())) {
            suiteModel = loadTestSuite(dataProviderParam.dataFile(), testSuiteInstance);
        }
        if (ArrayUtils.isNotEmpty(dataProviderParam.dataFiles())) {
            String combinedSuiteName = "";
            List<TestCase> combinedCases = [];
            Map<String, Object> combinedData = [:];
            dataProviderParam.dataFiles().each { fp ->
                if (StringUtils.isNotEmpty(fp)) {
                    TestSuite ts = loadTestSuite(fp, testSuiteInstance);
                    if (ts != null) {
                        combinedSuiteName = combinedSuiteName + " | " + ts.name;
                        if (CollectionUtils.isNotEmpty(ts.cases)) {
                            combinedCases.addAll(ts.cases);
                        }
                        if (MapUtils.isNotEmpty(ts.data)) {
                            combinedData.putAll(ts.data);
                        }
                    }
                }
            }
            if (suiteModel == null) {
                suiteModel = new TestSuite();
                suiteModel.name = combinedSuiteName;
                suiteModel.cases = combinedCases;
                suiteModel.data = combinedData;
            } else {
                if (CollectionUtils.isNotEmpty(combinedCases)) {
                    if (CollectionUtils.isNotEmpty(suiteModel.cases)) {
                        suiteModel.cases.addAll(combinedCases);
                    } else {
                        suiteModel.cases = combinedCases;
                    }
                }
                if (MapUtils.isNotEmpty(combinedData)) {
                    if (MapUtils.isNotEmpty(suiteModel.data)) {
                        suiteModel.data.putAll(combinedData);
                    } else {
                        suiteModel.data = combinedData;
                    }
                }
            }
        }
        return suiteModel;
    }
    
    TestSuite loadTestSuite(String filePath, Object testSuiteInstance) {
        String content = new ContentLoader().readContent(filePath, testSuiteInstance);
        content = content.trim();
        content = resolveIncludes(content, testSuiteInstance);
        
        JsonParser jsonParser = new JsonParser();
        TestSuite suiteModel = null;
        JsonArray casesJsonArray = null;
        if (content.startsWith('{')) {
            Map<String, Object> rawSuiteMap = new JsonSlurper().parseText(content);
            if (rawSuiteMap.get(TestSuite.DATA)) {
                //Resolve variables to make sure static types like request.body when using suite.data variables to be able to map to runtime object properly.
                content = RegistryUtil.getVariablesResolver(testSuiteInstance).resolveVariables(content, rawSuiteMap, null, null);
                if (testSuiteInstance instanceof SuiteDataAware) {
                    SuiteDataAware suiteDataAware = (SuiteDataAware) testSuiteInstance;
                    Map<String, Object> suiteData = ["${TestSuite.DATA}" : rawSuiteMap.get(TestSuite.DATA)];
                    suiteDataAware.setSuiteData(suiteData);
                }
            }
            suiteModel = JsonMappers.getJsonMapper().readValue(content, new TypeReference<TestSuite>() {});
            casesJsonArray = (JsonArray) ((JsonObject) jsonParser.parse(content)).get(TestSuite.CASES);
        } else {
            List<TestCase> testCases = JsonMappers.getJsonMapper().readValue(content, new TypeReference<List<TestCase>>() {});
            suiteModel = new TestSuite();
            suiteModel.setCases(testCases);
            casesJsonArray = (JsonArray) jsonParser.parse(content);
        }
        log.info("${suiteModel.cases ? suiteModel.cases.size() : 0} test cases are loaded from ${filePath}");
        if (CollectionUtils.isNotEmpty(suiteModel.cases)) {
            if (testSuiteInstance != null) {
                Method beforeLoadedApplier = ReflectionUtils.findMethodAnnotatedWith(testSuiteInstance.getClass(), BeforeLoaded.class, false);
                if (beforeLoadedApplier != null) {
                    if (!Modifier.isPublic(beforeLoadedApplier.getModifiers())) {
                        beforeLoadedApplier.setAccessible(true);
                    }
                    suiteModel.cases.each {
                        beforeLoadedApplier.invoke(testSuiteInstance, it);
                    };
                    casesJsonArray = (JsonArray) jsonParser.parse(JsonMappers.getJsonMapper().writeValueAsString(suiteModel.cases));
                }
            }
            resolveJsonStrings(suiteModel.cases, casesJsonArray);
        }
        return suiteModel;
    }

    private String resolveIncludes(String jsonStr, Object testSuiteInstance) {
        List<InclReplaceableExpr> includes = MiscUtils.extractIncludesAndOverwrites(jsonStr);
        if (CollectionUtils.isNotEmpty(includes)) {
            ContentLoader loader = new ContentLoader();
            includes.each { replExpr ->
                String includedContent = loader.readContent(replExpr.replaceLookupKey, testSuiteInstance)
                if (StringUtils.isNotEmpty(replExpr.overwriteJson)) {
                    includedContent = MiscUtils.overwriteJsonWithFlatten(includedContent, replExpr.overwriteJson);
                }
                if (DataConsts.DIRECTIVE_INCL_HEADERSAFE_TOKEN.equals(replExpr.preInclude)) {
                    includedContent = MiscUtils.headersafe(includedContent);
                } else if (StringUtils.isNotEmpty(replExpr.preInclude)) {
                    includedContent = ReflectionUtils.lookupAndInvokeFunc(replExpr.preInclude, testSuiteInstance, null, null, includedContent);
                }
                jsonStr = jsonStr.replace(replExpr.replaceableTarget, includedContent)
            }
        }
        
        return jsonStr;
    }

    private void resolveJsonStrings(List<TestCase> testCases, JsonArray tcJsonArray) {
        if (CollectionUtils.isEmpty(testCases)) {
            return;
        }
        if (tcJsonArray == null) {
            return;
        }
        for (int i = 0; i < testCases.size(); ++i) {
            resolveStepsJsonStrings(testCases[i].steps, (JsonArray) ((JsonObject) tcJsonArray[i]).get(DataConsts.FIELD_STEPS));
        }
    }

    private void resolveStepsJsonStrings(List<TestStep> steps, JsonArray jsonArray) {
        for (int i = 0; i < steps.size(); ++i) {
            TestStep step = steps[i];
            JsonObject stepJsonObj = (JsonObject) jsonArray[i];
            JsonObject expectedResponseJson = (JsonObject) stepJsonObj.get(DataConsts.FIELD_EXPECTED_RESPONSE);
            if (expectedResponseJson != null) {
                JsonObject expectedResponseBodyJson = expectedResponseJson.get(DataConsts.FIELD_BODY);
                if (expectedResponseBodyJson != null && !expectedResponseBodyJson.isJsonNull()) {
                    step.setExpectedResponseBodyJsonString(expectedResponseBodyJson.toString());
                }
            }
            if (step.request != null && step.request.body != null) {
                JsonObject jsonBody = (JsonObject) ((JsonObject) stepJsonObj.get(DataConsts.FIELD_REQUEST)).get(DataConsts.FIELD_BODY);
                step.request.setBodyJsonString(jsonBody.toString());
            }
        }
    }

}
