package izh.services.ddt.utils

import org.testng.annotations.Test
import izh.services.ddt.casemodel.TestCase
import izh.services.ddt.casemodel.TestStep
import izh.services.ddt.casemodel.TestSuite
import izh.services.ddt.consts.RegExps
import izh.services.ddt.extracted.ReplaceableExpr

import java.util.List
import java.util.regex.Matcher
import java.util.regex.Pattern
import org.testng.Assert

class MiscUtilsTest {

    @Test(description = "Read Value from map by nested key, like 'location.city'", groups = "framework")
    void testGetValueByNestedKey() {
        String key = "a.b.c"
        def map = [a: [b: [c: "d"]]]
        Assert.assertEquals(MiscUtils.getValueByNestedKey(map, key), map.a.b.c)
        
        TestSuite suite = new TestSuite();
        TestCase tc = new TestCase();
        List<TestCase> tcs = new ArrayList<>();
        tcs.add(tc);
        suite.setCases(tcs);
        tc.setCaseName("Test Case Name");
        TestStep step = new TestStep();
        step.apiName = "addItem";
        List<TestStep> steps = []
        steps.add(step);
        tc.setSteps(steps);
        Assert.assertEquals(MiscUtils.getValueByNestedKey(suite, "cases[0].caseName"), "Test Case Name");
        Assert.assertEquals(MiscUtils.getValueByNestedKey(suite, "cases[0].steps[0].apiName"), "addItem");
    }
    
    @Test(description = "Set Value to target map by nested key",groups = "framework")
    void testSetValueByNestedKey() {
        String key = "a.b.c"
        String val = "D"
        def map = [a: [b: [c: "d"]]]
        MiscUtils.setValueByNestedKey(map, key, val)
        Assert.assertEquals(map.a.b.c, val)
        // Should create parent object recursively even if there's no match.
        map = [:]
        MiscUtils.setValueByNestedKey(map, key, val)
        Assert.assertEquals(map.a.b.c, val)
        
        map = [
            "cases": [
                ["name": "case 0"],
                [
                    "name": "case 1",
                    "steps": [
                        ["api": "addItem"]
                    ]
                ]
             ]
        ]
        MiscUtils.setValueByNestedKey(map, "cases[0].name", "Case-00")
        Assert.assertEquals(map.cases[0].name, "Case-00")
        MiscUtils.setValueByNestedKey(map, "cases[1].steps[0].api", "addItemByCustomerId")
        Assert.assertEquals(map.cases[1].steps[0].api, "addItemByCustomerId")
    }
    
    @Test(description="Test overwrite json with flatten json", groups = "framework")
    void testOverwriteJsonWithFlatten() {
        String json = '{"cases": [{"name": "case 0"}, {"name": "case 1", "steps": [{"api": "addItem"}]}]}'
        String flattenOverwrite = '{"cases[1].steps[0].api": "addItemByCustomerId"}'
        String resultJsonStr = MiscUtils.overwriteJsonWithFlatten(json, flattenOverwrite)
        Assert.assertEquals(resultJsonStr, '{"cases":[{"name":"case 0"},{"name":"case 1","steps":[{"api":"addItemByCustomerId"}]}]}')
    }
    
    public static void main1(String[] args) {
        //            String str = "\"request1\": \" %include%=/default/create_cart_request.json\", \"request2\": \"%include% = /default/add_to_cart_request.json << {location.isZipLocated: false} \"";
        //            String regex = "\"\\s*%include%\\s*=\\s*([^\"\\s<]+)(\\s*<<\\s*(\\{[^\"<]+\\}))?\\s*\"";
                    
        //            String str = " \"\$\${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}\"";
        //            String str = "\$\${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}";
        //            String str = "\${default_add_item_to_cart_body.addRegularItemPayload} << {quantity: 2}";
        //            String str = "\${default_add_item_to_cart_body.addRegularItemPayload}";
                    String str = '${itemIdBy[${offerId}]}';
                    println "                 : " + str;
                    String regex = "(\")?\\s*((\\\$?)(\\\$\\{\\s*([^\"\\s<\\\$\\{\\}#]+)\\s*\\}(\\s*<<\\s*(\\{[^\"<\\\$#]+\\}))?))\\s*(\")?";
                    println regex;
                    Pattern p = Pattern.compile(regex);
                    Matcher m = p.matcher(str);
                    while (m.find()) {
                        println "group 0: " + m.group(0);
                        println "group 1: " + m.group(1);
                        println "group 2: " + m.group(2);
                        println "group 3: " + m.group(3);
                        println "group 4: " + m.group(4);
                        println "group 5: " + m.group(5);
                        println "group 6: " + m.group(6);
                        println "group 7: " + m.group(7);
                        println "group 8: " + m.group(8);
                        println "group 9: " + m.group(9);
                        println "group 10: " + m.group(10);
                    }
                    List<ReplaceableExpr> list = MiscUtils.extractVariablesAndOverwrites(str);
                    for (replExpr in list) {
                        println "replaceableTarget: " + replExpr.replaceableTarget;
                        println "replaceLookupKey: " + replExpr.replaceLookupKey;
                        println "overwriteJson: " + replExpr.overwriteJson;
                    }
                    
        ////            String str = "#createCart(\$\${default_request_payload.CREATE_CART})";
        //            String str = "#createCart(\$\${default_request_payload.CREATE_CART} << {location.isZipLocated: false})";
        ////            String str = "##createCart(\$\${default_request_payload.CREATE_CART} << {location.isZipLocated: false})";
        ////            String str = "\"##createCart(\$\${default_request_payload.CREATE_CART} << {location.isZipLocated: false})\"";
        //            List<FuncExpr> funcExprs = extractFuncExprs(str);
        //            for (expr in funcExprs) {
        //                println "completeExpr: " + expr.completeExpr;
        //                println "funcName: " + expr.funcName;
        //                println "paramExpr: " + expr.paramExpr;
        //            }
    }

    public static void main(String[] args) {
        System.out.println(RegExps.REGEX_INCLUDE_WITH_OVERWRITE);
        
        String s = "\"%include%=/default/add_to_cart_request.json << {location.isZipLocated: false}\"";
        System.out.println(s);
        Matcher m = RegExps.PATTERN_INCLUDE_WITH_OVERWRITE.matcher(s);
        while (m.find()) {
            System.out.println("groupCount: " + m.groupCount());
            System.out.println("group 0: " + m.group(0));
            System.out.println("group 1: " + m.group(1));
            System.out.println("group 2: " + m.group(2));
            System.out.println("group 3: " + m.group(3));
            System.out.println("group 4: " + m.group(4));
            System.out.println("group 5: " + m.group(5));
            System.out.println("group 6: " + m.group(6));
            System.out.println("group 7: " + m.group(7));
            System.out.println("group 8: " + m.group(8));
            System.out.println("group 9: " + m.group(9));
        }
        
        System.out.println();
        s = "%include%=/default/add_to_cart_request.json << {location.isZipLocated: false}";
        System.out.println(s);
        m = RegExps.PATTERN_INCLUDE_WITH_OVERWRITE.matcher(s);
        while (m.find()) {
            System.out.println("groupCount: " + m.groupCount());
            System.out.println("group 0: " + m.group(0));
            System.out.println("group 1: " + m.group(1));
            System.out.println("group 2: " + m.group(2));
            System.out.println("group 3: " + m.group(3));
            System.out.println("group 4: " + m.group(4));
            System.out.println("group 5: " + m.group(5));
            System.out.println("group 6: " + m.group(6));
            System.out.println("group 7: " + m.group(7));
            System.out.println("group 8: " + m.group(8));
        }
        
        System.out.println();
        s = "\"%%include%=/default/add_to_cart_request.json << {location.isZipLocated: false}\"";
        System.out.println(s);
        m = RegExps.PATTERN_INCLUDE_WITH_OVERWRITE.matcher(s);
        while (m.find()) {
            System.out.println("groupCount: " + m.groupCount());
            System.out.println("group 0: " + m.group(0));
            System.out.println("group 1: " + m.group(1));
            System.out.println("group 2: " + m.group(2));
            System.out.println("group 3: " + m.group(3));
            System.out.println("group 4: " + m.group(4));
            System.out.println("group 5: " + m.group(5));
            System.out.println("group 6: " + m.group(6));
            System.out.println("group 7: " + m.group(7));
            System.out.println("group 8: " + m.group(8));
            System.out.println("group 9: " + m.group(9));
        }
        
        System.out.println();
        s = "\"%%escape-include%=/default/add_to_cart_request.json << {location.isZipLocated: false}\"";
        System.out.println(s);
        m = RegExps.PATTERN_INCLUDE_WITH_OVERWRITE.matcher(s);
        while (m.find()) {
            System.out.println("groupCount: " + m.groupCount());
            System.out.println("group 0: " + m.group(0));
            System.out.println("group 1: " + m.group(1));
            System.out.println("group 2: " + m.group(2));
            System.out.println("group 3: " + m.group(3));
            System.out.println("group 4: " + m.group(4));
            System.out.println("group 5: " + m.group(5));
            System.out.println("group 6: " + m.group(6));
            System.out.println("group 7: " + m.group(7));
            System.out.println("group 8: " + m.group(8));
            System.out.println("group 9: " + m.group(9));
        }
    }
}
