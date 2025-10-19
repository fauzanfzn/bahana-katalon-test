import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import groovy.json.JsonSlurper

// Test 1: Producer - POST Request
println "Starting Producer Test - POST Request"
def response = WS.sendRequest(findTestObject('POST_Create_User'))

// Verify POST response
assert response.getStatusCode() == 201 : "Expected status code 201, but got ${response.getStatusCode()}"
def jsonSlurper = new JsonSlurper()
def responseBody = jsonSlurper.parseText(response.getResponseText())

// Basic verification of POST response
assert responseBody.title == 'Test Post' : "Title doesn't match"
assert responseBody.body == 'This is a test post' : "Body doesn't match"
assert responseBody.userId == 1 : "UserId doesn't match"

println "Producer Test - POST successful with ID: ${responseBody.id}"

// Test 2: Consumer - GET Request
println "Starting Consumer Test - GET Request"
def getResponse = WS.sendRequest(findTestObject('GET_User_Posts'))

// Verify GET response
assert getResponse.getStatusCode() == 200 : "Expected status code 200, but got ${getResponse.getStatusCode()}"
def getResponseBody = jsonSlurper.parseText(getResponse.getResponseText())

// Basic verification of GET response
assert getResponseBody.id == 1 : "ID doesn't match"
assert getResponseBody.userId != null : "UserId is missing"
assert getResponseBody.title != null : "Title is missing"
assert getResponseBody.body != null : "Body is missing"

println "Consumer Test - GET successful"
println "Test completed successfully!"