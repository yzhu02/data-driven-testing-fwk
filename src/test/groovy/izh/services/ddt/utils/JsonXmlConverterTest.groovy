package izh.services.ddt.utils

import org.testng.annotations.Test

class JsonXmlConverterTest {

    JsonXmlConverter converter = new JsonXmlConverter();
   
    @Test(enabled=false)
    public void testXmlToJsonString() {
        String xml = JsonXmlConverterTest.class.getResourceAsStream("sample.xml").text;
        println xml;
        String json = converter.xmlToJson(xml);
        println json;
    }

    @Test(enabled=false)
    public void testJsonToXmlString() {
        String json = JsonXmlConverterTest.class.getResourceAsStream("sample.json").text;
        println json;
        String xml = converter.jsonToXml(json);
        println xml;
    }
    
    public static void main(String[] args) {
        JsonXmlConverterTest test = new JsonXmlConverterTest();
        test.testJsonToXmlString();
    }
}
