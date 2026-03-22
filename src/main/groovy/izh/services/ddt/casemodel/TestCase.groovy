package izh.services.ddt.casemodel
/**
 * Represents a test case.
 * Test Case contains
 * 1) Case number - TestRail document number
 * 2) Case Name - Name and short desc.
 * 3) TestSteps -  Sequence of test steps
 * @author yzhu02
 */
class TestCase {

    /**
     * A unique case number for this test case.
     */
    String caseId
    
    /**
     * A readable and meaningful name to represent this test case.
     */
    String caseName
    
    /**
     * To define the steps for this test case.
     */
    List<TestStep> steps

    @Override
    String toString() {
        return "Test Case [$caseId] - $caseName"
    }
}
