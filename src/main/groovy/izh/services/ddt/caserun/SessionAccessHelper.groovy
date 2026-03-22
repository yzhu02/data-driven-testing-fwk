package izh.services.ddt.caserun

import java.util.Map;
import izh.services.ddt.consts.DataConsts;
import izh.services.ddt.utils.MiscUtils;
import groovy.util.logging.Log4j;

/**
 * 
 * @author yzhu02
 *
 */
@Log4j
class SessionAccessHelper {

    void saveToSession(Map<String, Object> session, String name, Object value) {
        String sessionKeyPrefix = "${DataConsts.SESSION_KEY}.";
        if (name.startsWith(sessionKeyPrefix)) {
            name = name.substring(sessionKeyPrefix.length());
        }
        session.put(name, value);
    }

    Object readFromSession(Map<String, Object> session, String name) {
        Object value = session.get(name);
        if (value != null) {
            return value;
        }
        String sessionKeyPrefix = "${DataConsts.SESSION_KEY}.";
        if (name.startsWith(sessionKeyPrefix)) {
            name = name.substring(sessionKeyPrefix.length());
            value = session.get(name);
            if (value != null) {
                return value;
            }
        }
        return MiscUtils.getValueByNestedKey(session, name);
    }
}
