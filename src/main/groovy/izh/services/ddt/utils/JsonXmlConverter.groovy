package izh.services.ddt.utils

import groovy.json.JsonSlurper
import groovy.util.logging.Log4j
import groovy.xml.MarkupBuilder

/**
 * 
 * @author yzhu02
 *
 */
@Log4j
class JsonXmlConverter {

    String jsonToXml(String jsonStr) {
        return jsonToXml(jsonStr, null);
    }

    String jsonToXml(String jsonStr, String parentElemName) {
        Object parsedObj = new JsonSlurper().parseText(jsonStr);
        String xml = toXml(parsedObj);
        if (parentElemName) {
            return "<${parentElemName}>${xml}</${parentElemName}>";
        } else {
            return xml;
        }
    }
    
    String toXml(Object obj) {
        if (obj == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (obj instanceof Collection || obj.getClass().isArray()) {
            obj.each {
                elem -> sb.append(toXml(elem));
            };
        } else if (obj instanceof Map) {
            obj.each {
                k, v -> v instanceof Map || v instanceof Collection ? sb.append("<${k}>").append(toXml(v)).append("</${k}>") : sb.append("<${k}>${v}</${k}>");
            }
        } else {
            sb.append(obj.toString());
        }
        return sb.toString();
    }
    
    String xmlToJson(String xmlStr) {
        return xmlToJson(xmlStr, null);
    }
    
    String xmlToJson(String xmlStr, String parentElemName) {
        Node node = new XmlParser().parseText(xmlStr);
        String json = nodeToJson(node);
        if (parentElemName) {
            return "{${parentElemName}: ${json}}";
        } else {
            return json;
        }
    }
    
    String nodeToJson(Node node) {
        if (node == null || node.name() == null) {
            return null;
        }
        if (node.value() == null) {
            return "{\"${node.name()}\": null}";
        } else if (node.value() instanceof String) {
            return "{\"${node.name()}\": \"${node.value()}\"}";
        } else if (node.value() instanceof Number) {
            return "{\"${node.name()}\": ${node.value()}}";
        } else if (node.value() instanceof Boolean) {
            return "{\"${node.name()}\": ${node.value()}}";
        } else {
            String childJson = objToJsonEntry(node.value());
            return "{\"${node.name()}\": ${childJson}}";
        }
    }
    
    private String objToJsonEntry(Object obj) {
        if (obj == null) {
            return null;
        } else if (obj instanceof String) {
            return "\"${obj.toString()}\"";
        } else if (obj instanceof Number) {
            return obj.toString();
        } else if (obj instanceof Boolean) {
            return obj.toString();
        } else if (obj instanceof Node) {
            if (obj.value() == null) {
                return "\"${obj.name()}\": null";
            } else if (obj.value() instanceof String) {
                return "\"${obj.name()}\": \"${obj.value()}\"";
            } else if (obj.value instanceof Number) {
                return "\"${obj.name()}\": ${obj.value()}";
            } else if (obj.value instanceof Boolean) {
                return "\"${obj.name()}\": ${obj.value()}";
            } else {
                String valJsonEntry = objToJsonEntry(obj.value());
                return "\"${obj.name()}\": ${valJsonEntry}";
            }
        } else if (obj instanceof NodeList) {
            NodeList nodeList = (NodeList) obj;
            if (nodeList.size() < 1) {
                return '{}';
            } else {
                StringBuilder sb = new StringBuilder();
                if (nodeList.size() == 1) {
                    if (nodeList.get(0) instanceof Node) {
                        sb.append('{\"').append(nodeList.get(0).name()).append('\": ').append(objToJsonEntry(nodeList.get(0).value())).append('}');
                    } else {
                        return objToJsonEntry(nodeList.get(0));
                    }
                } else {
                    boolean isChildrenNamesSame = true;
                    String childName0 = nodeList.get(0).name();
                    for (int i=1; i<nodeList.size(); ++i) {
                        if (!nodeList.get(i).name().equals(childName0)) {
                            isChildrenNamesSame = false;
                            break;
                        }
                    }
                    sb.append(isChildrenNamesSame ? '[' : '{');
                    nodeList.eachWithIndex {c, idx ->
                        String childJson = objToJsonEntry(c);
                        if (childJson != null) {
                            sb.append(childJson);
                        }
                        if (idx < nodeList.size() - 1) {
                            sb.append(',');
                        }
                    };
                    sb.append(isChildrenNamesSame ? ']' : '}');
                }
                return sb.toString();
            }
        } else {
            log.error("Unable to convert node to json: ${obj}");
            return null;
        }
    }
    
}
