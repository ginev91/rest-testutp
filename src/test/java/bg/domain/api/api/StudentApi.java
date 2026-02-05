package bg.domain.api.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import bg.domain.api.model.Student;

import static io.restassured.RestAssured.*;

public class StudentApi {
    static {
        RestAssured.baseURI = "http://185.164.240.21/api";
    }

    private static final String USER = "john";
    private static final String PASS = "1234";
    private static final String ADMIN_USER = "anna";
    private static final String ADMIN_PASS = "5678";

    public static Response createStudent(Student student, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .contentType("application/json")
                    .body(student)
                    .post("/students");
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .contentType("application/json")
                .body(student)
                .post("/students");
    }

    public static Response getStudent(int id, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .get("/students/" + id);
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .get("/students/" + id);
    }

    public static Response updateStudent(int id, Student student, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .contentType("application/json")
                    .body(student)
                    .put("/students/" + id);
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .contentType("application/json")
                .body(student)
                .put("/students/" + id);
    }

    public static Response deleteStudent(int id, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .delete("/students/" + id);
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .delete("/students/" + id);
    }

    public static Response getStudentAsUser(int id, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(USER + "fake", PASS + "fake")
                    .get("/students/" + id);
        }
        return given()
                .auth().preemptive().basic(USER, PASS)
                .get("/students/" + id);
    }

    public static Response createStudentAsUser(Student student) {
        return io.restassured.RestAssured.given()
                .auth().preemptive().basic(USER, PASS)
                .contentType("application/json")
                .body(student)
                .post("/students");
    }

    public static Response updateStudentAsUser(int id, Student student) {
        return io.restassured.RestAssured.given()
                .auth().preemptive().basic(USER, PASS)
                .contentType("application/json")
                .body(student)
                .put("/students/" + id);
    }

    public static Response deleteStudentAsUser(int id) {
        return io.restassured.RestAssured.given()
                .auth().preemptive().basic(USER, PASS)
                .delete("/students/" + id);
    }
}