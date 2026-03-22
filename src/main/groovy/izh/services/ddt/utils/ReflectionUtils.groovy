package izh.services.ddt.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import org.apache.commons.lang.StringUtils;
import com.google.gson.JsonParser;
import izh.services.ddt.caserun.VariablesResolver;
import izh.services.ddt.extracted.FuncExpr;
import groovy.json.JsonSlurper;
import groovy.util.logging.Log4j;
import io.restassured.response.Response;

/**
 * @author yzhu02
 */
@Log4j
abstract class ReflectionUtils {

    // Recursively find annotation to the class. If not find, go super class.
    static <A extends Annotation> A findAnnotation(Class<?> targetClass, Class<A> annotationClass) {
        if (targetClass == null) {
            return null;
        }
        A annotation = targetClass.getAnnotation(annotationClass);
        return annotation != null ? annotation : findAnnotation(targetClass.getSuperclass(), annotationClass);
    }

    static Method findMethodAnnotatedWith(Class<?> targetClass, Class<? extends Annotation> annotation, boolean publicOnly) {
        if (targetClass == null || annotation == null) {
            return null;
        }
        if (publicOnly) {
            Method[] methods = targetClass.getMethods();
            for (Method m : methods) {
                if (m.isAnnotationPresent(annotation)) {
                    return m;
                }
            }
        } else {
            Class<?> klass = targetClass;
            while (klass != Object.class) {
                Method[] declaredMethods = klass.getDeclaredMethods();
                for (Method m : declaredMethods) {
                    if (m.isAnnotationPresent(annotation)) {
                        return m;
                    }
                }
                klass = klass.getSuperclass();
            }
        }
        return null;
    }
    
    static List<Method> findMethodsAnnotatedWith(Class<?> targetClass, Class<? extends Annotation> annotation, boolean publicOnly) {
        if (targetClass == null || annotation == null) {
            return null;
        }
        List<Method> resultMethods = new ArrayList<>();
        if (publicOnly) {
            Method[] methods = targetClass.getMethods();
            for (Method m : methods) {
                if (m.isAnnotationPresent(annotation)) {
                    resultMethods.add(m);
                }
            }
        } else {
            Class<?> klass = targetClass;
            while (klass != Object.class) {
                Method[] declaredMethods = klass.getDeclaredMethods();
                for (Method m : declaredMethods) {
                    if (m.isAnnotationPresent(annotation)) {
                        resultMethods.add(m);
                    }
                }
                klass = klass.getSuperclass();
            }
        }
        return resultMethods;
    }
    
    static Object lookupAndInvokeFunc(FuncExpr funcExpr, Object onInstance,
        Map<String, Object> config, Map<String, Object> session, VariablesResolver variablesResolver) {
        if (funcExpr == null) {
            return null;
        }
        Object param = null;
        if (StringUtils.isNotEmpty(funcExpr.paramExpr)) {
            param = funcExpr.paramExpr;
            String resolvedParamJsonStr = funcExpr.paramExpr;
            if (MiscUtils.containsVariable(funcExpr.paramExpr)) {
                resolvedParamJsonStr = variablesResolver.resolveVariables(funcExpr.paramExpr, config, session, null);
            }
            if (MiscUtils.isJsonString(resolvedParamJsonStr)) {
                param = new JsonSlurper().parseText(new JsonParser().parse(resolvedParamJsonStr).toString());
            } else {
//                if (StringUtils.isNumeric(resolvedParamJsonStr)) {
//                    param = Integer.valueOf(resolvedParamJsonStr);
//                } else if (resolvedParamJsonStr.contains('.')) {
//                    try {
//                        param = Double.valueOf(resolvedParamJsonStr);
//                    } catch (Exception e) {
//                    }
//                }
            }
        }
        return lookupAndInvokeFunc(funcExpr.funcName, onInstance, config, session, param);
    }
    
    static Object lookupAndInvokeFunc(String funcName, Object onInstance,
        Map<String, Object> config, Map<String, Object> session, Object customParam) {
        
        Class<?> onClass = onInstance.getClass();
        Method func = null;
        
        if (customParam != null) {
            //Trying to match method with 3 args to pass: config, session, customParam
            func = findMethodWith3Args(funcName, onInstance, customParam);
            if (func != null) {
                if (func.getParameterTypes()[2] == String.class) {
                    return func.invoke(onInstance, config, session, customParam.toString());
                } else {
                    return func.invoke(onInstance, config, session, customParam);
                }
            }

            //Trying to match method with 2 args to pass: session, customParam
            func = findMethodWith2Args(funcName, onInstance, customParam);
            if (func != null) {
                if (func.getParameterTypes()[1] == String.class) {
                    return func.invoke(onInstance, session, customParam.toString());
                } else {
                    return func.invoke(onInstance, session, customParam);
                }
            }
            try {
                //Trying to match method with 1 arg for customParam only
                func = onClass.getMethod(funcName, customParam.getClass());
            } catch (Exception e) {}
            if (func != null) {
                return func.invoke(onInstance, customParam);
            }
        } else {
            try {
                //Trying to match method with 2 args to pass: config, session
                func = onClass.getMethod(funcName, Map.class, Map.class);
            } catch (Exception e) {}
            if (func != null) {
                return func.invoke(onInstance, config, session);
            }

            try {
                //Trying to match method with 1 arg for session only
                func = onInstance.getClass().getMethod(funcName, Map.class);
            } catch (Exception e) {}
            if (func != null) {
                return func.invoke(onInstance, session);
            }

            try {
                //Trying to match method with 0 arg
                func = onInstance.getClass().getMethod(funcName);
            } catch (Exception e) {}
            if (func != null) {
                return func.invoke(onInstance);
            }
        }
        
        func = findMethod(onClass, funcName);
        if (func != null) {
            //Trying to match by the method found by name, may not be needed as almost has been taken care of in above matching
            Class<?>[] paramTypes = func.getParameterTypes();
            if (paramTypes == null || paramTypes.length == 0) {
                return func.invoke(onInstance);
            } else {
                if (paramTypes.length == 3) {
                    if (paramTypes[0] == Map.class && paramTypes[1] == Map.class) {
                        if (customParam != null) {
                            if (paramTypes[2] == String.class) {
                                return func.invoke(onInstance, config, session, customParam.toString());
                            } else {
                                return func.invoke(onInstance, config, session, customParam);
                            }
                        } else {
                            return func.invoke(onInstance, config, session, customParam);
                        }
                    } else {
                        log.error("Cannot reflect and invoke ${funcName}() with paramTypes: ${paramTypes} ");
                    }
                } else if (paramTypes.length == 2) {
                    if (paramTypes[0] == Map.class) {
                        if (customParam != null) {
                            if (paramTypes[1] == String.class) {
                                return func.invoke(onInstance, session, customParam.toString());
                            } else {
                                return func.invoke(onInstance, session, customParam);
                            }
                        } else {
                            if (paramTypes[1] == Map.class) {
                                return func.invoke(onInstance, config, session);
                            } else {
                                return func.invoke(onInstance, session, customParam);
                            }
                        }
                    } else {
                        log.error("Cannot reflect and invoke ${funcName}() with paramTypes: ${paramTypes} ");
                    }
                } else if (paramTypes.length == 1) {
                    if (customParam != null) {
                        if (paramTypes[0] == String.class) {
                            return func.invoke(onInstance, customParam.toString());
                        } else {
                            if (paramTypes[0] == Map.class) {
                                if (customParam instanceof Map) {
                                    return func.invoke(onInstance, customParam);
                                } else {
                                    return func.invoke(onInstance, session);
                                }
                            } else {
                                return func.invoke(onInstance, customParam);
                            }
                        }
                    } else {
                        if (paramTypes[0] == Map.class) {
                            return func.invoke(onInstance, session);
                        } else {
                            return func.invoke(onInstance, customParam);
                        }
                    }
                } else {
                    log.error("Cannot reflect and invoke ${funcName}() with paramTypes: ${paramTypes} ");
                }
            }
        }
        
        try {
            Method mDelegateGetter = onInstance.getClass().getMethod("getDelegate", null);
            if (mDelegateGetter != null) {
                Object delegate = mDelegateGetter.invoke(onInstance, null);
                if (delegate != null) {
                    return lookupAndInvokeFunc(funcName, delegate, config, session, customParam);
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        
        log.error("Cannot reflect and invoke ${funcName}() ");
        
        return null;
    }
    
    static Method findMethodWith3Args(String funcName, Object onInstance, Object customParam3) {
        Class<?> onClass = onInstance.getClass();
        Method func = null;
        if (customParam3 instanceof Map) {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class, Map.class);
            } catch (Exception e) {}
        } else if (customParam3 instanceof String) {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class, String.class);
            } catch (Exception e) {}
        } else if (customParam3 instanceof Integer) {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class, Integer.class);
            } catch (Exception e) {}
        } else if (customParam3 instanceof Double) {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class, Double.class);
            } catch (Exception e) {}
        } else if (customParam3 instanceof Response) {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class, Response.class);
            } catch (Exception e) {}
        } else {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class, Object.class);
            } catch (Exception e) {}
        }
        return func;
    }
    
    static Method findMethodWith2Args(String funcName, Object onInstance, Object customParam2) {
        Class<?> onClass = onInstance.getClass();
        Method func = null;
        if (customParam2 instanceof Map) {
            try {
                func = onClass.getMethod(funcName, Map.class, Map.class);
            } catch (Exception e) {}
        } else if (customParam2 instanceof String) {
            try {
                func = onClass.getMethod(funcName, Map.class, String.class);
            } catch (Exception e) {}
        } else if (customParam2 instanceof Integer) {
            try {
                func = onClass.getMethod(funcName, Map.class, Integer.class);
            } catch (Exception e) {}
        } else if (customParam2 instanceof Double) {
            try {
                func = onClass.getMethod(funcName, Map.class, Double.class);
            } catch (Exception e) {}
        } else if (customParam2 instanceof Response) {
            try {
                func = onClass.getMethod(funcName, Map.class, Response.class);
            } catch (Exception e) {}
        } else {
            try {
                func = onClass.getMethod(funcName, Map.class, Object.class);
            } catch (Exception e) {}
        }
        return func;
    }

    static Method findMethod(Class<?> targetClass, String methodName) {
        Method[] methods = targetClass.getMethods();
        if (methods == null || methods.length == 0) {
            return null;
        }
        for (Method m : methods) {
            if (m.name.equals(methodName)) {
                return m;
            }
        }
        return null;
    }

}
