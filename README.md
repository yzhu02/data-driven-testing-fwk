# Data Driven Testing Framework (DDT)
==================
## Overview
The framework provides a JSON based and Data-Driven way to write integration tests.
It is built on top of TestNG data provider.
The framework is written in Groovy.
It is typically recommended for the scenario tests for RESTful service APIs with request/response in JSON format.
The main vision is to:
* make the test case to be data driven
* maintain and manage the test data in centralized place
* focus on the test data only to reflect the target scenario without being bothered by unrelated code

## API Configuration
The API configuration is specified by "apiConfigFile" and "apiPostActionsFile" attributes on @ConfigParameter annotation which is annotated on BaseTestSuite.
By default (extending from BaseTestSuite), they are specified as "src/main/resources/api.json" and "src/main/resources/api_post_actions.json"

api.json defines the API details in JSON like below:

{

  "cartService": {

    "baseUrl": "${cartService.baseUrl}",

    "headers": "${cartService.headers}",

    "createCart": {

      "method": "POST",

      "path": "/v3/cart",

      "responseSchemaPath": "schema/emptyCartSchema.json"

    },

    "addItems": {

      "method": "POST",

      "path": "/v3/cart/${cartId}/items",

      "responseSchemaPath": "schema/cartSchema.json"

    }

  }

}

It should have service name, baseUrl, headers, respective APIs with associated http method, path and response schema path defined properly.
In runtime, the variables enclosed in ${} will be replaced by values defined in effective env file or the values from the map dynamically put in runtime.

api_post_actions.json defines built-in post actions after an API call is done. For example, to set "cartId" variable to be used in subsequent steps wherever referenced as ${cartId}.

## ENV configuration
The env location is specified by "envLocation" attribute on @ConfigParameter annotation which is annotated on BaseTestSuite.
By default (extending from BaseTestSuite), it is specified as "env".
The env is determined by "testEnv" vm argument. If vm argument doesn't exist, then will determine by "testEnv" attribute of @DataProviderParameter annotation which annotated on test suite class.
With "testEnv" given, the actual env file will be resolved as "env/${testEnv}.json", for example "env/prodd.json".
Any env specific configuration should go to env config file.

## Variables
Variables can be defined in env config file, api config file and test data files enclosed by "${}". For example,
{"baseUrl": "${cartService.baseUrl}"} will be resolved as {"baseUrl": "http://cartservice-app.p-ebf.pangeasvcscart.services.w.com/cart-service-app"} with given "baseUrl" defined in prodd.json.

In some cases, you may want to replace entire value text including double quotes. In that case, you use "$${}". For example,
{"storeIds": "$${data.storeIds.SanBruno}"} will be resolved as {"storeIds": [5457,2648,5434,2031,2280,5426]} with given property defined in prodd.json.

A special usage is for "apiName" defined in data file like:
* "apiName": "${cartService.createCart}"
Here the variable is not simply to replace string value, but is to load all details of the referenced API from API configuration file.

You can always set any variables to the map (Map<String, Object> session) passed in corresponding context for particular test cases,
and to be used in subsequent steps by referencing enclosed with "${}" or "$${}". 

## Compute values dynamically by function call
A function returned values can be defined in test data files by enclosed function name like "#computeValue()".
For example, given {"customerId": "#randomCustomerId()"}, the framework will call randomeCustomerId() method (optionally passing Map of "session" as parameter if defined)
and use the returned value to assign to "customerId" field.

Similarly to variables, you may want to replace entire value text including double quotes. In that case, you use "##randomCustomerId()" instead of "#randomCustomerId".

## Defining test data
Please refer to "src/test/resources/cart/geo_location_tests.json".
* "caseId" defines a unique identification for a test case.
* "caseName" defines a readable and meaningful name for a test case.
* "steps" defines the required steps in order for a test case.
* "apiName" refers to an API defined in API configuration for framework to 'know' the detail of the given API including baseUrl, http method, path, headers, etc.
* "request.body" defines exact request payload to call the API.
* "expectedResponse" defines what and how to assert for the response in JSON structure.
* "validateResponseSchema" specify whether do schema validation for the response.  

## Basic assertion
In normal cases, the value specified for the fields under "expectedResponse" is interpreted as 'assertEquals'.

## Schema assertion
The schema meta is defined in separate json file and referenced by "responseSchemaPath" in API configuration. You use "validateResponseSchema" under "expectedResponse" to indicate whether do schema validation. 

## Expression assertion
You can use keyword of $value to refer to the current field value. When $value occurs, the text given is interpreted as groovy script and the expression is to be asserted as true.
For example, given {"statusCode": "$value == 200 || $value == 201"}, the framework will execute "$value == 200 || $value == 201" as Groovy script with $value replaced with actual status code and the expression is asserted to be true.

## Customized assertion
Use @CustomAssertion to annotate a method to execute customized assertions for particular caseId and caseStep.

## Set variables in runtime
Use @CustomAssertion to annotate a method to set variable values to passed context for particular caseId and caseStep. The variables will be available for subsequent steps.

## Customized steps
In some cases, you don't care the detail of particular step. For example, for tests of checkout, you want to prepare cart first but you don't care the detail of preparing cart.
In that case, you simply put {"stepName": "#prepareCart()"} in the step, assuming the method of "prepareCart()" is already available either from framework or your own test suite.

You can also explicitly set runtime variable values returned from customized step method by 
{"stepName": "customerId=#generateCustomerId()"} 
or 
{"stepName": "[customerId,cartId]=#generateCustomerAndCart()"} 
if an array is returned from the customized step method. 
The variable "customerId" and "cartId" will be available in subsequent steps referring by ${customerId} and ${cartId}.

## Temporarily enable particular test cases
Use "enabledTestCases" attribute with comma separated test case ids on @DataProviderParameter annotation.
