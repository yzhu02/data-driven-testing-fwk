package izh.services.ddt.ext

import izh.services.ddt.caserun.ActionExprProcessor;
import izh.services.ddt.caserun.CustomLineValidator;
import izh.services.ddt.caserun.DefaultActionExprProcessor;
import izh.services.ddt.caserun.DefaultVariablesResolver;
import izh.services.ddt.caserun.VariablesResolver;
import izh.services.ddt.utils.JsonXmlConverter

/**
 * 
 * @author yzhu02
 *
 */
class RegistryEntry {

    private VariablesResolver variablesResolver = new DefaultVariablesResolver();
    private ActionExprProcessor actionExprProcessor = new DefaultActionExprProcessor();
    private JsonXmlConverter jsonXmlConverter = new JsonXmlConverter();
    private CustomLineValidator customLineValidator = null;

    private double diffAsZero = 0.0000000000001d;
    private boolean tolerantNumberByString = false;
    
    VariablesResolver getVariablesResolver() {
        return variablesResolver;
    }
    
    void setVariablesResolver(VariablesResolver variablesResolver) {
        this.variablesResolver = variablesResolver;
    }

    ActionExprProcessor getActionExprProcessor() {
        return actionExprProcessor;
    }

    void setActionExprProcessor(ActionExprProcessor actionExprProcessor) {
        this.actionExprProcessor = actionExprProcessor;
    }

    JsonXmlConverter getJsonXmlConverter() {
        return jsonXmlConverter;
    }
    
    void setJsonXmlConverter(JsonXmlConverter jsonXmlConverter) {
        this.jsonXmlConverter = jsonXmlConverter;
    }
    
    CustomLineValidator getCustomLineValidator() {
        return customLineValidator;
    }

    void setCustomLineValidator(CustomLineValidator customLineValidator) {
        this.customLineValidator = customLineValidator;
    }
    
    double getDiffAsZero() {
        return diffAsZero;
    }

    void setDiffAsZero(double diffAsZero) {
        this.diffAsZero = diffAsZero;
    }

    boolean isTolerantNumberByString() {
        return tolerantNumberByString;
    }

    void setTolerantNumberByString(boolean tolerantNumberByString) {
        this.tolerantNumberByString = tolerantNumberByString;
    }

}
