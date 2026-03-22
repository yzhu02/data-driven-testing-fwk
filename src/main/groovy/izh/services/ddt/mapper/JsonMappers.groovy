package izh.services.ddt.mapper;

import org.codehaus.jackson.map.AnnotationIntrospector;
import org.codehaus.jackson.map.DeserializationConfig.Feature;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize;
import org.codehaus.jackson.map.introspect.JacksonAnnotationIntrospector;
import org.codehaus.jackson.xc.JaxbAnnotationIntrospector;

/**
 * Jackson ObjectMapper is used to deserialize class from Json string.
 * Groovy native JsonBuilder / JsonOutput does not support it.
 */
abstract class JsonMappers {

    private static ObjectMapper objectMapper = new ObjectMapper();

    static {
        // Add both JSON and Jackson Annotation Introspectors to enable both @Jaxb and @Json Annotations
        objectMapper.setAnnotationIntrospector(AnnotationIntrospector.pair(new JaxbAnnotationIntrospector(),
                new JacksonAnnotationIntrospector()));
        objectMapper.setSerializationInclusion(JsonSerialize.Inclusion.NON_NULL);
        objectMapper.configure(Feature.USE_BIG_DECIMAL_FOR_FLOATS, true);
        objectMapper.configure(Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    static ObjectMapper getJsonMapper() {
        return objectMapper;
    }

}
