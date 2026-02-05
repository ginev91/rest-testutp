package bg.domain.api.model;

public class Book {
    public String title;
    public String author;
    public int availableCopies;

    public Book() {}
    public Book(String title, String author, int availableCopies) {
        this.title = title;
        this.author = author;
        this.availableCopies = availableCopies;
    }
}