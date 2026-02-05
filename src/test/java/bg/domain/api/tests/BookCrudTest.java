package bg.domain.api.tests;

import bg.domain.api.api.BookApi;
import bg.domain.api.model.Book;
import org.testng.annotations.*;

import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class BookCrudTest {
    private int bookId;
    private String randomizedPreffix;

    @BeforeClass
    public void setup() {
        randomizedPreffix = "25191016-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + "-";
    }
    @Test(priority = 1)
    public void createBook_Positive() {

        Book book = new Book(randomizedPreffix + "book-title", randomizedPreffix + "book-author", 5);
        String href = BookApi.createBook(book, false)
                .then().statusCode(201)
                .body("title", equalTo(book.title))
                .extract().jsonPath().getString("_links.self.href");

        bookId = Integer.parseInt(href.substring(href.lastIndexOf('/') + 1));
    }

    @Test(priority = 2, dependsOnMethods = "createBook_Positive")
    public void createBook_Duplicate_ShouldReturn409() {
        Book duplicate = new Book(randomizedPreffix + "book-title", randomizedPreffix + "book-author", 5);
        BookApi.createBook(duplicate, false)
                .then().statusCode(409);
    }

    @Test(priority = 3, dependsOnMethods = "createBook_Positive")
    public void getBook_Positive() {
        BookApi.getBook(bookId, false)
                .then().statusCode(200)
                .body("title", equalTo(randomizedPreffix + "book-title"));
    }

    @Test(priority = 4, dependsOnMethods = "getBook_Positive")
    public void updateBook_Positive() {
        Book updated = new Book(randomizedPreffix + "book-title-edited", randomizedPreffix + "book-author-edited", 8);
        BookApi.updateBook(bookId, updated, false)
                .then().statusCode(200)
                .body("title", equalTo(updated.title));
    }

    @Test(priority = 5, dependsOnMethods = "updateBook_Positive")
    public void getBook_AfterUpdate() {
        BookApi.getBook(bookId, false)
                .then().statusCode(200)
                .body("title", equalTo(randomizedPreffix + "book-title-edited"));
    }

    @Test(priority = 6, dependsOnMethods = "getBook_AfterUpdate")
    public void deleteBook_Positive() {
        BookApi.deleteBook(bookId, false)
                .then().statusCode(200);
    }

    @Test(priority = 7, dependsOnMethods = "deleteBook_Positive")
    public void getDeletedBook_Negative() {
        BookApi.getBook(bookId, false)
                .then().statusCode(404);
    }

    @Test(priority = 8)
    public void getBook_NotFound_Negative() {
        BookApi.getBook(-1, false)
                .then().statusCode(404);
    }

    @Test(priority = 9)
    public void postBook_InvalidBody_Negative() {
        Book invalid = new Book("", "", -1);
        BookApi.createBook(invalid, false)
                .then().statusCode(400);
    }

    @Test(priority = 10)
    public void getBook_AsUser_NotFound() {
        BookApi.getBookAsUser(-1, false)
                .then().statusCode(403);
    }

    @Test(priority = 11)
    public void unauthCreateBook_ShouldReturn401() {
        Book book = new Book(randomizedPreffix + "noauth-book", randomizedPreffix + "noauth-author", 2);
        BookApi.createBook(book, true)
                .then().statusCode(401);
    }

    @Test(priority = 12)
    public void unauthGetBook_ShouldReturn401() {
        BookApi.getBook(bookId, true)
                .then().statusCode(401);
    }

    @Test(priority = 13)
    public void unauthUpdateBook_ShouldReturn401() {
        Book updated = new Book(randomizedPreffix + "unauth-updated", randomizedPreffix + "unauth-updated-author", 4);
        BookApi.updateBook(bookId, updated, true)
                .then().statusCode(401);
    }

    @Test(priority = 14)
    public void unauthDeleteBook_ShouldReturn401() {
        BookApi.deleteBook(bookId, true)
                .then().statusCode(401);
    }

    @Test(priority = 15)
    public void userCannotCreateBook_ShouldReturn403() {
        Book book = new Book(randomizedPreffix + "forbidden-title", randomizedPreffix + "forbidden-author", 1);
        BookApi.createBookAsUser(book)
                .then().statusCode(403);
    }

    @Test(priority = 16, dependsOnMethods = "createBook_Positive")
    public void userCannotUpdateBook_ShouldReturn403() {
        Book updated = new Book(randomizedPreffix + "should-not-update", randomizedPreffix + "should-not-update", 1);
        BookApi.updateBookAsUser(bookId, updated)
                .then().statusCode(403);
    }

    @Test(priority = 17, dependsOnMethods = "createBook_Positive")
    public void userCannotDeleteBook_ShouldReturn403() {
        BookApi.deleteBookAsUser(bookId)
                .then().statusCode(403);
    }


}