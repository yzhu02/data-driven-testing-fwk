package izh.services.ddt.casemodel

import javax.xml.bind.annotation.XmlElement

/**
 * 
 * @author yzhu02
 *
 */
class TestSuite {

    static final String DATA = "data";
    static final String CASES = "cases";
    
    @XmlElement(name = "suiteName")
    String name;

    Map<String, Object> data;

    List<TestCase> cases;
}
