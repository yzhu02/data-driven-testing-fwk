package izh.services.ddt.ext;

import izh.services.ddt.caserun.ActionExprProcessor;
import izh.services.ddt.caserun.CustomLineValidator;
import izh.services.ddt.caserun.VariablesResolver;
import izh.services.ddt.utils.JsonXmlConverter;

/**
 * 
 * @author yzhu02
 *
 */
class RegistryUtil {

    static VariablesResolver getVariablesResolver(Object ownerInstance) {
        return Registry.instance().getVariablesResolver(getClassFrom(ownerInstance));
    }
    
    static ActionExprProcessor getActionExprProcessor(Object ownerInstance) {
        return Registry.instance().getActionExprProcessor(getClassFrom(ownerInstance));
    }

    static JsonXmlConverter getJsonXmlConverter(Object ownerInstance) {
        return Registry.instance().getJsonXmlConverter(getClassFrom(ownerInstance));
    }
    
    static CustomLineValidator getCustomLineValidator(Object ownerInstance) {
        return Registry.instance().getCustomLineValidator(getClassFrom(ownerInstance));
    }

    static double getDiffAsZero(Object ownerInstance) {
        return Registry.instance().getDiffAsZero(getClassFrom(ownerInstance));
    }

    static boolean isTolerantNumberByString(Object ownerInstance) {
        return Registry.instance().isTolerantNumberByString(getClassFrom(ownerInstance));
    }

    private static Class<?> getClassFrom(Object ownerInstance) {
        if (ownerInstance == null) {
            return null;
        }
        if (ownerInstance instanceof Class) {
            return (Class<?>) ownerInstance;
        }
        return ownerInstance.getClass();
    }
}
