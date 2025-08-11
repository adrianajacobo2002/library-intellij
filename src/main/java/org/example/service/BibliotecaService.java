package org.example.service;

import org.example.config.Database;
import org.example.dao.BookDAO;
import org.example.dao.LoanDAO;
import org.example.models.Book;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class BibliotecaService {

    private final BookDAO bookDAO = new BookDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    private void requireNonBlank(String value, String field) throws BusinessException {
        if (value == null || value.isBlank()) {
            throw new BusinessException("El campo '"+field + "' es obligatorio.");
        }
    }

    public void addBook(String title, String author, String isbn) throws Exception {
        requireNonBlank("title", title);
        requireNonBlank("isbn", isbn);
        try (Connection conn = Database.getConnection()){
            conn.setAutoCommit(false);
            try {
                long id = bookDAO.insertBook(new Book(title.trim(), author == null ? "": author.trim(), isbn.trim()), conn);
                conn.commit();
                System.out.println("Libro agregado con ID" + id);
            }catch (SQLException sqle){
                conn.rollback();
                if ("23505". equals(sqle.getSQLState()))
                    throw new BusinessException("Ya existe un libro con ese ISBN");
                throw sqle;
            } catch (Exception e){
                conn.rollback();
                throw e;
            }
        }

    }

    public void listActiveBooks() throws Exception {
        try (Connection conn = Database.getConnection()){
            List<Book> books = bookDAO.listActive(conn);
            if (books.isEmpty()) System.out.println("No hay libros activos");
            books.forEach(System.out::println);
        }
    }

    public void loanByTitle(String title) throws Exception {
        requireNonBlank(title, "title");
        try (Connection conn = Database.getConnection()){
            conn.setAutoCommit(false);

            try {
                Book book = bookDAO.findActiveByTitle(title.trim(), conn)
                        .orElseThrow(() -> new BusinessException("No existe un libro activo con ese título"));
                if (book.isLoaned())
                    throw new BusinessException("El libro ya está prestado");
                if (loanDAO.hasActiveLoan(book.getId(), conn))
                    throw new BusinessException("Ya existe un préstamo activo para ese libro");

                bookDAO.setLoaned(book.getId(), true, conn);
                loanDAO.createLoan(book.getId(), conn);
                conn.commit();
                System.out.println("Préstamo realizado");
            }catch (Exception e){
                conn.rollback();
                throw e;
            }
        }
    }

    public void returnByTitle(String title) throws Exception {
        requireNonBlank(title, "title");
        try (Connection conn = Database.getConnection()){
            conn.setAutoCommit(false);
            try {
                Book book = bookDAO.findActiveByTitle(title.trim(), conn)
                        .orElseThrow(()-> new BusinessException("No existe un libro activo con ese título"));
                if (!book.isLoaned())
                    throw new BusinessException("Ese libro no está prestado");

                loanDAO.closeActiveLoan(book.getId(), conn);
                bookDAO.setLoaned(book.getId(), false, conn);
                conn.commit();
                System.out.println("Devolución registrada.");
            } catch (Exception e){
                conn.rollback();
                throw e;
            }
        }
    }

    public void deactivateByTitle(String title) throws Exception {
        requireNonBlank(title, "title");
        try (Connection conn = Database.getConnection()){
            conn.setAutoCommit(false);
            try {
                Book book = bookDAO.findActiveByTitle(title.trim(), conn)
                        .orElseThrow(()-> new BusinessException("No existe un libro activo con ese título"));
                if (book.isLoaned())
                    throw new BusinessException("No puedes desactivar un libro prestado. Devuelvelo primero");
                bookDAO.deactivate(book.getId(), conn);
                conn.commit();
                System.out.println("Libro desactivado");
            }catch (Exception e){
                conn.rollback();
                throw e;
            }
        }
    }

    public void reactivateByTitle(String title) throws Exception {
        requireNonBlank(title, "title");
        try (Connection conn = Database.getConnection()){
            conn.setAutoCommit(false);
            try {
                Book book = bookDAO.findInactiveByTitle(title.trim(), conn)
                        .orElseThrow(()-> new BusinessException("No existe un libro inactivo con ese título"));
                bookDAO.reactivate(book.getId(), conn);
                conn.commit();
                System.out.println("Libro reactivado");
            } catch (Exception e){
                conn.rollback();
                throw e;
            }
        }
    }
}
