package tests;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.ITestResult;
import org.testng.annotations.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ContactListTest extends BaseTest {

    private String token;
    private String contactId;
    private String savedEmail;

    private static ExtentReports extent;
    private static ExtentTest test;

    @BeforeSuite
    public void setupReport() {
        ExtentSparkReporter reporter = new ExtentSparkReporter("ContactListReport.html");
        extent = new ExtentReports();
        extent.attachReporter(reporter);
    }

    @AfterMethod
    public void getResult(ITestResult result) {
        if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test Passed Successfully");
        } else if (result.getStatus() == ITestResult.FAILURE) {
            test.fail(result.getThrowable());
        } else {
            test.skip("Test Skipped");
        }
    }

    @AfterSuite
    public void tearDownReport() {
        extent.flush();
    }

    @Test(priority = 1)
    public void addUser() {
        test = extent.createTest("Add User Test");

        savedEmail = "test" + System.currentTimeMillis() + "@fake.com";

        String body = "{\n" +
                "  \"firstName\": \"Test\",\n" +
                "  \"lastName\": \"User\",\n" +
                "  \"email\": \"" + savedEmail + "\",\n" +
                "  \"password\": \"myPassword\"\n" +
                "}";

        Response response = given()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .post("/users")
                .then()
                .statusCode(201)
                .extract().response();

        token = response.jsonPath().getString("token");

        test.info("User created with email: " + savedEmail);
        test.pass("User Added Successfully");

        System.out.println("User Added Successfully");
    }

    @Test(priority = 2)
    public void getUserProfile() {
        test = extent.createTest("Get User Profile Test");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/users/me")
                .then()
                .statusCode(200)
                .body("email", equalTo(savedEmail));

        test.info("User profile fetched");
        test.pass("User Profile Retrieved Successfully");

        System.out.println("User profile created Successfully");
    }

    @Test(priority = 3)
    public void updateUser() {
        test = extent.createTest("Update User Test");

        String body = "{\n" +
                "  \"firstName\": \"Updated\",\n" +
                "  \"lastName\": \"Username\",\n" +
                "  \"email\": \"" + savedEmail + "\",\n" +
                "  \"password\": \"myNewPassword\"\n" +
                "}";

        given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .patch("/users/me")
                .then()
                .statusCode(200);

        test.info("User profile updated");
        test.pass("User Profile Updated Successfully");

        System.out.println("User profile updated Successfully");
    }

    @Test(priority = 4)
    public void loginUser() {
        test = extent.createTest("Login User Test");

        String body = "{\n" +
                "  \"email\": \"" + savedEmail + "\",\n" +
                "  \"password\": \"myNewPassword\"\n" +
                "}";

        Response response = given()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .post("/users/login")
                .then()
                .statusCode(200)
                .extract().response();

        token = response.jsonPath().getString("token");

        test.info("User logged in with updated password");
        test.pass("User Logged In Successfully");

        System.out.println("User Logged in Successfully");
    }

    @Test(priority = 5)
    public void addContact() {
        test = extent.createTest("Add Contact Test");

        String body = "{\n" +
                "  \"firstName\": \"John\",\n" +
                "  \"lastName\": \"Doe\",\n" +
                "  \"birthdate\": \"1970-01-01\",\n" +
                "  \"email\": \"jdoe@fake.com\",\n" +
                "  \"phone\": \"8005555555\",\n" +
                "  \"street1\": \"1 Main St.\",\n" +
                "  \"street2\": \"Apartment A\",\n" +
                "  \"city\": \"Anytown\",\n" +
                "  \"stateProvince\": \"KS\",\n" +
                "  \"postalCode\": \"12345\",\n" +
                "  \"country\": \"USA\"\n" +
                "}";

        Response response = given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .post("/contacts")
                .then()
                .statusCode(201)
                .extract().response();

        contactId = response.jsonPath().getString("_id");

        test.info("Contact created with ID: " + contactId);
        test.pass("Contact Added Successfully");

        System.out.println("Contact Added Successfully");
    }

    @Test(priority = 6)
    public void getContactList() {
        test = extent.createTest("Get Contact List Test");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/contacts")
                .then()
                .statusCode(200);

        test.pass("Contact List Retrieved Successfully");
    }

    @Test(priority = 7)
    public void getSingleContact() {
        test = extent.createTest("Get Single Contact Test");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/contacts/" + contactId)
                .then()
                .statusCode(200)
                .body("firstName", equalTo("John"));

        test.pass("Single Contact Retrieved Successfully");

        System.out.println("Contact List added Successfully");
    }

    @Test(priority = 8)
    public void updateContactPut() {
        test = extent.createTest("Update Contact PUT Test");

        String body = "{\n" +
                "  \"firstName\": \"Amy\",\n" +
                "  \"lastName\": \"Miller\",\n" +
                "  \"birthdate\": \"1992-02-02\",\n" +
                "  \"email\": \"amiller@fake.com\",\n" +
                "  \"phone\": \"8005554242\",\n" +
                "  \"street1\": \"13 School St.\",\n" +
                "  \"street2\": \"Apt. 5\",\n" +
                "  \"city\": \"Washington\",\n" +
                "  \"stateProvince\": \"QC\",\n" +
                "  \"postalCode\": \"A1A1A1\",\n" +
                "  \"country\": \"Canada\"\n" +
                "}";

        given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .put("/contacts/" + contactId)
                .then()
                .statusCode(200)
                .body("email", equalTo("amiller@fake.com"));

        test.pass("Full Contact Updated Successfully");

        System.out.println("Full Contact List Updated Successfully");
    }

    @Test(priority = 9)
    public void updateContactPatch() {
        test = extent.createTest("Update Contact PATCH Test");

        String body = "{ \"firstName\": \"Anna\" }";

        given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .patch("/contacts/" + contactId)
                .then()
                .statusCode(200)
                .body("firstName", equalTo("Anna"));

        test.pass("Partial Contact Updated Successfully");

        System.out.println("Partial Contact List Updated Successfully");
    }

    @Test(priority = 10)
    public void logoutUser() {
        test = extent.createTest("Logout User Test");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/users/logout")
                .then()
                .statusCode(200);

        test.pass("User Logged Out Successfully");

        System.out.println("User logged out Successfully");
    }
}