package izh.services.ddt.ext;

import izh.services.ddt.caserun.ActionExprProcessor;
import izh.services.ddt.caserun.CustomLineValidator;
import izh.services.ddt.caserun.DefaultActionExprProcessor;
import izh.services.ddt.caserun.DefaultVariablesResolver;
import izh.services.ddt.caserun.VariablesResolver;
import izh.services.ddt.utils.JsonXmlConverter;

/**
 * 
 * @author yzhu02
 *
 */
class Registry {

    static Registry INSTANCE = new Registry();
    
    static RegistryEntry DEFAULT_ENTRY = new RegistryEntry();
    
    private Map<Class<?>, RegistryEntry> entriesByTestClasses = new HashMap<>();
    
    private Registry() {
    }
    
    static Registry instance() {
        return INSTANCE;
    }
    
    void registerVariablesResolver(Class<?> onWhich, VariablesResolver variablesResolver) {
        getEntry(onWhich).setVariablesResolver(variablesResolver);
    }
    
    void registerActionExprProcessor(Class<?> onWhich, ActionExprProcessor actionExprProcessor) {
        getEntry(onWhich).setActionExprProcessor(actionExprProcessor);
    }

    void registerJsonXmlConverter(Class<?> onWhich, JsonXmlConverter jsonXmlConverter) {
        getEntry(onWhich).setJsonXmlConverter(jsonXmlConverter);
    }
    
    void registerCustomLineValidator(Class<?> onWhich, CustomLineValidator customLineValidator) {
        getEntry(onWhich).setCustomLineValidator(customLineValidator);
    }

    void registerDiffAsZero(Class<?> onWhich, double diffAsZero) {
        getEntry(onWhich).setDiffAsZero(diffAsZero);
    }
    
    void registerTolerantNumberByString(Class<?> onWhich, boolean tolerantNumberByString) {
        getEntry(onWhich).setTolerantNumberByString(tolerantNumberByString);
    }

    VariablesResolver getVariablesResolver(Class<?> onWhich) {
        return getEntry(onWhich).getVariablesResolver();
    }
    
    ActionExprProcessor getActionExprProcessor(Class<?> onWhich) {
        return getEntry(onWhich).getActionExprProcessor();
    }

    JsonXmlConverter getJsonXmlConverter(Class<?> onWhich) {
        return getEntry(onWhich).getJsonXmlConverter();
    }
    
    CustomLineValidator getCustomLineValidator(Class<?> onWhich) {
        return getEntry(onWhich).getCustomLineValidator();
    }

    double getDiffAsZero(Class<?> onWhich) {
        return getEntry(onWhich).getDiffAsZero();
    }

    boolean isTolerantNumberByString(Class<?> onWhich) {
        return getEntry(onWhich).isTolerantNumberByString();
    }
    
    RegistryEntry getEntry(Class<?> onWhich) {
        if (onWhich == null) {
            return DEFAULT_ENTRY;
        }
        RegistryEntry entry = entriesByTestClasses.get(onWhich);
        if (entry == null) {
            entry = new RegistryEntry();
            entriesByTestClasses.put(onWhich, entry);
        }
        return entry;
    }
    
    void registerVariablesResolver(VariablesResolver variablesResolver) {
        registerVariablesResolver(null, variablesResolver);
    }
    
    void registerActionExprProcessor(ActionExprProcessor actionExprProcessor) {
        registerActionExprProcessor(null, actionExprProcessor);
    }

    void registerJsonXmlConverter(JsonXmlConverter jsonXmlConverter) {
        registerJsonXmlConverter(null, jsonXmlConverter);
    }
    
    void registerCustomLineValidator(CustomLineValidator customLineValidator) {
        registerCustomLineValidator(null, customLineValidator);
    }

    void registerDiffAsZero(double diffAsZero) {
        registerDiffAsZero(null, diffAsZero);
    }
    
    void registerTolerantNumberByString(boolean tolerantNumberByString) {
        registerTolerantNumberByString(null, tolerantNumberByString);
    }
    
    VariablesResolver getVariablesResolver() {
        return getVariablesResolver(null);
    }
    
    ActionExprProcessor getActionExprProcessor() {
        return getActionExprProcessor(null);
    }

    JsonXmlConverter getJsonXmlConverter() {
        return getJsonXmlConverter(null);
    }
    
    CustomLineValidator getCustomLineValidator() {
        return getCustomLineValidator(null);
    }

    double getDiffAsZero() {
        return getDiffAsZero(null);
    }

    boolean isTolerantNumberByString() {
        return isTolerantNumberByString(null);
    }

}
