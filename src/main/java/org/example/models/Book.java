package org.example.models;

public class Book {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private boolean loaned;
    private boolean active;

    public Book(Long id, String title, String author, String isbn, boolean loaned, boolean active) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.loaned = loaned;
        this.active = active;
    }

    public Book(String title, String author, String isbn) {
        this(null, title, author, isbn, false, true);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public boolean isLoaned() {
        return loaned;
    }

    public boolean isActive() {
        return active;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setLoaned(boolean loaned) {
        this.loaned = loaned;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        String estado = active ? (loaned ? "Prestado" : "Disponible") : "Inactivo";
        return String.format("[%d] %s - %s | ISBN: %s | %s", id, title, author, isbn, estado);
    }
}
