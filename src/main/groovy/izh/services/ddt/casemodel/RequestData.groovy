package izh.services.ddt.casemodel;

import java.util.Map;
import javax.xml.bind.annotation.XmlTransient;

/**
 * Represents request details including request headers, request body and query params.
 * @author yzhu02
 */
class RequestData {
    Map<String, String> headers
    Map<String, Object> body
    Map<String, String> queryParams
    @XmlTransient
    String bodyJsonString;
}
