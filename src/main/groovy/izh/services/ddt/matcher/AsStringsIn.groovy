package izh.services.ddt.matcher

import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Factory;
import org.hamcrest.Matcher;

/**
 * 
 * @author yzhu02
 *
 */
class AsStringsIn extends BaseMatcher<String> {

    private final Collection<String> expectIn;
    
    AsStringsIn(Collection<String> expectIn) {
        this.expectIn = expectIn;
    }

    AsStringsIn(String[] expectIn) {
        this.expectIn = Arrays.asList(expectIn);
    }

    @Override
    boolean matches(Object obj) {
        if (obj == null) {
            return expectIn.contains(null);
        }
        String[] strVals = obj.toString().split(',');
        for (String str : strVals) {
            if (!expectIn.contains(str.trim())) {
                return false;
            }
        }
        return true;
    }

    @Override
    void describeTo(Description buffer) {
        buffer.appendText("all are in ");
        buffer.appendValueList("{", ", ", "}", expectIn);
    }
    
    @Factory
    static Matcher<String> asStringsIn(Collection<String> expectIn) {
        return new AsStringsIn(expectIn);
    }
    
    @Factory
    static Matcher<String> asStringsIn(String[] expectIn) {
        return new AsStringsIn(expectIn);
    }
}
