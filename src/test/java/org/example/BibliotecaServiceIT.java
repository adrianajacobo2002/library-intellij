package org.example;

import org.example.config.Database;
import org.example.dao.BookDAO;
import org.example.models.Book;
import org.example.service.BibliotecaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class BibliotecaServiceIT {

    BibliotecaService svc;
    BookDAO bookDAO;

    @BeforeEach
    void cleanDb() throws Exception{
        try (Connection c = Database.getConnection()){
            c.createStatement().execute("TRUNCATE TABLE loans RESTART IDENTITY CASCADE");
            c.createStatement().execute("TRUNCATE TABLE books RESTART IDENTITY CASCADE");
        }
        svc = new BibliotecaService();
        bookDAO = new BookDAO();
    }

    @Test
    @DisplayName("1) Agregar y encontrar libro activo")
    void agregarYListar() throws Exception{
        svc.addBook("Clean Code", "Robert C. Martin", "9780132350884");
        try (Connection c = Database.getConnection()){
            var activos = bookDAO.listActive(c);
            assertEquals(1, activos.size());
            assertEquals("Clean Code", activos.get(0).getTitle());
            assertFalse(activos.get(0).isLoaned());
            assertTrue(activos.get(0).isActive());

        }
    }

    @Test
    @DisplayName("2) Prestar y devolver por título")
    void prestarYDevolver() throws Exception{
        svc.addBook("Harry Potter", "J.K. Rowling", "1234567890");
        svc.loanByTitle("Harry Potter");

        try (Connection c = Database.getConnection()){
            Optional<Book> b = bookDAO.findActiveByTitle("Harry Potter", c);
            assertTrue(b.isPresent());
            assertTrue(b.get().isLoaned());
        }

        svc.returnByTitle("Harry Potter");
        try (Connection c = Database.getConnection()){
            Optional<Book> b = bookDAO.findActiveByTitle("Harry Potter", c);
            assertTrue(b.isPresent());
            assertFalse(b.get().isLoaned());
        }
    }

    @Test
    @DisplayName("3) Desactivar y reactivar libro")
    void desactivarYReactivar() throws Exception{
        svc.addBook("DDD", "Evans", "111222333");
        svc.deactivateByTitle("DDD");

        try (Connection c = Database.getConnection()){
            assertTrue(bookDAO.findActiveByTitle("DDD", c).isEmpty());
            assertTrue(bookDAO.findInactiveByTitle("DDD", c).isPresent());
        }

        svc.reactivateByTitle("DDD");
        try (Connection c = Database.getConnection()){
            assertTrue(bookDAO.findActiveByTitle("DDD", c).isPresent());
        }
    }

}
