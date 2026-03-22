---- Data-Driving Testing Framework: ----
(1) Support JSON based data-driven
(2) Only test data is maintained in data file.
(3) Service API and env config are defined maintained separately coming with framework out-of-box.
(4) Service API config can use '${}' like variables defined in env config files.
(6) Test data in data file can define and control steps and assertions.
(7) Test data in data file can use '${}' like variables defined in api and env config files.
(8) Test case code can dynamically set session variables to be used by subsequent steps within the same test case.
(9) Test data in data file can use '${}' like variables set dynamically in runtime.
(10) Test data in data file can use '#dosomething()' like statement to assign values dynamically by calling 'dosomething()' method in runtime.
(11) Support $${} like variables to replace entire double quoted text.
(12) Support ##callXXXMethod() like callback functions to replace entire double quoted text with returned value from the function.
(13) Test data in data file can put groovy script for automatic assertions, the script should contain built-in variable of '$value' to represent the runtime field value.
(14) Support customized assertions by using @TestStepAssertion annotation.
(15) Support schema assertion.
(16) Support to enable particular test cases by using 'enabledCases' in @DataAssistance annotation.
*(17) Some reusable common steps like preparing cart for checkout tests  come with framework out-of-box.
*(18) ESB/Auth token is taken care of by fwk automatically.

-- Far future (optional) --
No test suite required