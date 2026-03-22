package izh.services.ddt.caserun

import org.testng.annotations.Test
import org.testng.Assert

class ResponseValidatorTest {

    @Test
    public void testPathToQuoteWhenWithspace() {
        ResponseValidator rv = new ResponseValidator();
        
        String s = rv.pathToQuoteWhenWithspace('billers.Celular postpago[0].id');
        println s;
        Assert.assertEquals(s, 'billers."Celular postpago"[0].id');
        
        s = rv.pathToQuoteWhenWithspace('billers.Celular postpago.id');
        println s;
        Assert.assertEquals(s, 'billers."Celular postpago".id');
        
        s = rv.pathToQuoteWhenWithspace('billers.celular.postpago[0].id');
        println s;
        Assert.assertEquals(s, 'billers.celular.postpago[0].id');
        
        s = rv.pathToQuoteWhenWithspace('billers.celular.postpago.id');
        Assert.assertEquals(s, 'billers.celular.postpago.id');
    }

}
