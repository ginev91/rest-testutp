package bg.domain.api.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import bg.domain.api.model.Book;

import static io.restassured.RestAssured.*;

public class BookApi {
    static {
        RestAssured.baseURI = "http://185.164.240.21/api";
    }
    private static final String USER = "john";
    private static final String PASS = "1234";
    private static final String ADMIN_USER = "anna";
    private static final String ADMIN_PASS = "5678";

    public static Response createBook(Book book, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .contentType("application/json")
                    .body(book)
                    .post("/books");
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .contentType("application/json")
                .body(book)
                .post("/books");
    }

    public static Response getBook(int id, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .get("/books/" + id);
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .get("/books/" + id);
    }

    public static Response updateBook(int id, Book book, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .contentType("application/json")
                    .body(book)
                    .put("/books/" + id);
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .contentType("application/json")
                .body(book)
                .put("/books/" + id);
    }

    public static Response deleteBook(int id, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(ADMIN_USER + "fake", ADMIN_PASS + "fake")
                    .delete("/books/" + id);
        }
        return given()
                .auth().preemptive().basic(ADMIN_USER, ADMIN_PASS)
                .delete("/books/" + id);
    }

    public static Response getBookAsUser(int id, boolean unauth) {
        if(unauth) {
            return given()
                    .auth().preemptive().basic(USER + "fake", PASS + "fake")
                    .get("/books/" + id);
        }
        return given()
                .auth().preemptive().basic(USER, PASS)
                .get("/books/" + id);
    }
    public static Response createBookAsUser(Book book) {
        return io.restassured.RestAssured.given()
                .auth().preemptive().basic(USER, PASS)
                .contentType("application/json")
                .body(book)
                .post("/books");
    }

    public static Response updateBookAsUser(int id, Book book) {
        return io.restassured.RestAssured.given()
                .auth().preemptive().basic(USER, PASS)
                .contentType("application/json")
                .body(book)
                .put("/books/" + id);
    }

    public static Response deleteBookAsUser(int id) {
        return io.restassured.RestAssured.given()
                .auth().preemptive().basic(USER, PASS)
                .delete("/books/" + id);
    }
}