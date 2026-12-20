package airtribe.projects.library_management_system.entity;

import airtribe.projects.library_management_system.constants.LibraryConstants;
import airtribe.projects.library_management_system.util.Validator;

import java.time.Year;
import java.util.Objects;

/**
 * Catalog record for a title. Physical copies are {@link BookItem}s.
 */
public class Book {

    private String title;
    private String author;
    private final String isbn;
    private Year publicationYear;
    private String genre;

    public Book(String title, String author, String isbn, Year publicationYear) {
        this(title, author, isbn, publicationYear, LibraryConstants.DEFAULT_GENRE);
    }

    public Book(String title, String author, String isbn, Year publicationYear, String genre) {
        this.title = Validator.requireText(title, "Title");
        this.author = Validator.requireText(author, "Author");
        this.isbn = Validator.normalizeIsbn(isbn);
        this.publicationYear = Validator.requirePublicationYear(publicationYear);
        this.genre = genre == null || genre.isBlank()
                ? LibraryConstants.DEFAULT_GENRE
                : genre.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = Validator.requireText(title, "Title");
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = Validator.requireText(author, "Author");
    }

    public String getIsbn() {
        return isbn;
    }

    public Year getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Year publicationYear) {
        this.publicationYear = Validator.requirePublicationYear(publicationYear);
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre == null || genre.isBlank()
                ? LibraryConstants.DEFAULT_GENRE
                : genre.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Book book)) {
            return false;
        }
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return title + " by " + author + " [" + isbn + ", " + publicationYear + ", " + genre + "]";
    }
}
