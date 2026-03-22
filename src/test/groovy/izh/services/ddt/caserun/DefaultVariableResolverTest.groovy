package izh.services.ddt.caserun

import org.testng.Assert
import org.testng.annotations.Test

/**
 * VariableResolver is the heart of our Domain Specific Language (DSL) logic.
 * It is dynamicly replace pre-defined variable, and invoke method via java reflection.
 */
class DefaultVariableResolverTest {

    private DefaultVariablesResolver variableResolver = new DefaultVariablesResolver()

    /**
     * $$ Variable Replacement should remove surround '"' (double quote)
     */
    @Test
    void testVariableResolved() {
        // given empty session and pre-defined configuration
        Map config = [:];
        Map session = [:]
        config.storeids = [:]
        config.storeids.SanBruno = ["123456", "234567"]
        // when resolve method called
        String variableResolved = variableResolver.resolve('\"storeIds\": \"\$\${storeids.SanBruno}\"', config, session, null, this)
        // $$Variable replacement should remove double quote
        Assert.assertEquals(variableResolved, '\"storeIds\": [\"123456\",\"234567\"]')
        Assert.assertTrue(variableResolved.contains("123456"))
        // Expect String array, not an Integer array
        session.put("itemIds", ["123", "456"])
        variableResolved = variableResolver.resolveVariables('${session.itemIds}', config, session, null)
        Assert.assertEquals(variableResolved, '["123","456"]')
        
        session.offerId = "525DAE5B05534BC08472681673F142E8"
//        session.itemIdBy = ["${session.offerId}":"72001d11-7b7b-444f-a3df-9fee38049c8e"]
        session.itemIdBy = ["525DAE5B05534BC08472681673F142E8":"72001d11-7b7b-444f-a3df-9fee38049c8e"]
        variableResolved = variableResolver.resolveVariables('${itemIdBy[${offerId}]}', config, session, null)
        Assert.assertEquals(variableResolved, session.itemIdBy[session.offerId])
    }

}
