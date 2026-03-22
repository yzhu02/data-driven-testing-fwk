package izh.services.ddt.caserun

/**
 * 
 * @author yzhu02
 *
 */
interface VariablesResolver {

    String resolve(String originalStr, Map<String, Object> config, Map<String, Object> session, Map<String, Object> resolvedRequest, Object testSuiteInstance);
    
    String resolveVariables(String originalStr, Map<String, Object> config, Map<String, Object> session, Map<String, Object> resolvedRequest);
}
