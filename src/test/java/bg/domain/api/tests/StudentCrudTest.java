package bg.domain.api.tests;

import bg.domain.api.api.StudentApi;
import bg.domain.api.model.Student;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.annotations.*;

import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class StudentCrudTest {
    private int studentId;
    private String randomizedPreffix;

    @BeforeClass
    public void setup() {
        randomizedPreffix = "25191016-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + "-";
    }

    @AfterClass
    public void cleanup() {
        if (studentId > 0) {
            try {
                StudentApi.deleteStudent(studentId, false);
                System.out.println("Cleaned up student with ID: " + studentId);
            } catch (Exception e) {
                System.out.println("Could not clean up student: " + e.getMessage());
            }
        }
    }

    @Test(priority = 1)
    public void createStudent_Positive() throws JsonProcessingException {
        Student student = new Student(randomizedPreffix + "student", randomizedPreffix + "student@mail.com");
        String json = new ObjectMapper().writeValueAsString(student);
        System.out.println("STUDENT JSON SENT: " + json);
        String href = StudentApi.createStudent(student, false)
                .then().statusCode(201)
                .body("name", equalTo(student.name))
                .extract().jsonPath().getString("_links.self.href");
        studentId = Integer.parseInt(href.substring(href.lastIndexOf('/') + 1));
    }

    @Test(priority = 2, dependsOnMethods = "createStudent_Positive")
    public void createDuplicateStudent_ShouldReturn409() {
        Student student = new Student(randomizedPreffix + "student", randomizedPreffix + "student@mail.com");
        StudentApi.createStudent(student, false)
                .then().statusCode(409);
    }

    @Test(priority = 3, dependsOnMethods = "createStudent_Positive")
    public void getStudent_Positive() {
        StudentApi.getStudent(studentId, false)
                .then().statusCode(200)
                .body("name", equalTo(randomizedPreffix + "student"));
    }

    @Test(priority = 4, dependsOnMethods = "createStudent_Positive")
    public void getStudent_AsUser_positive() {
        StudentApi.getStudentAsUser(studentId, false)
                .then().statusCode(200)
                .body("name", equalTo(randomizedPreffix + "student"));
    }

    @Test(priority = 5, dependsOnMethods = "getStudent_Positive")
    public void updateStudent_Positive() {
        Student updated = new Student(randomizedPreffix + "student-edited", randomizedPreffix + "student@mail.com");
        StudentApi.updateStudent(studentId, updated, false)
                .then().statusCode(200)
                .body("name", equalTo(randomizedPreffix + "student-edited"));
    }

    @Test(priority = 6, dependsOnMethods = "updateStudent_Positive")
    public void getStudent_AfterUpdate() {
        StudentApi.getStudent(studentId, false)
                .then().statusCode(200)
                .body("name", equalTo(randomizedPreffix + "student-edited"));
    }

    @Test(priority = 7, dependsOnMethods = "getStudent_AfterUpdate")
    public void deleteStudent_Positive() {
        StudentApi.deleteStudent(studentId, false)
                .then().statusCode(200);
    }

    @Test(priority = 8, dependsOnMethods = "deleteStudent_Positive")
    public void getDeletedStudent_Negative() {
        StudentApi.getStudent(studentId, false)
                .then().statusCode(404);
    }

    @Test(priority = 9)
    public void getStudent_NotFound_Negative() {
        StudentApi.getStudent(-1, false)
                .then().statusCode(404);
    }

    @Test(priority = 10)
    public void getStudent_AsUser_NotFound() {
        StudentApi.getStudentAsUser(-1, false)
                .then().statusCode(404);
    }

    @Test(priority = 11)
    public void unauthCreateStudent_ShouldReturn401() {
        Student student = new Student(randomizedPreffix + "noauth", randomizedPreffix + "noauth@mail.com");
        StudentApi.createStudent(student, true)
                .then().statusCode(401);
    }

    @Test(priority = 12)
    public void unauthGetStudent_ShouldReturn401() {
        StudentApi.getStudent(studentId, true)
                .then().statusCode(401);
    }

    @Test(priority = 13)
    public void unauthUpdateStudent_ShouldReturn401() {
        Student updated = new Student(randomizedPreffix + "unauth", randomizedPreffix + "unauth@mail.com");
        StudentApi.updateStudent(studentId, updated, true)
                .then().statusCode(401);
    }

    @Test(priority = 14)
    public void unauthDeleteStudent_ShouldReturn401() {
        StudentApi.deleteStudent(studentId, true)
                .then().statusCode(401);
    }

    @Test(priority = 15)
    public void userCannotCreateStudent_ShouldReturn403() {
        Student student = new Student(randomizedPreffix + "forbidden-student", randomizedPreffix + "forbidden-student@mail.com");
        StudentApi.createStudentAsUser(student)
                .then().statusCode(403);
    }

    @Test(priority = 16, dependsOnMethods = "createStudent_Positive")
    public void userCannotUpdateStudent_ShouldReturn403() {
        Student updated = new Student(randomizedPreffix + "should-not-update", randomizedPreffix + "should-not-update@mail.com");
        StudentApi.updateStudentAsUser(studentId, updated)
                .then().statusCode(403);
    }

    @Test(priority = 17, dependsOnMethods = "createStudent_Positive")
    public void userCannotDeleteStudent_ShouldReturn403() {
        StudentApi.deleteStudentAsUser(studentId)
                .then().statusCode(403);
    }



}