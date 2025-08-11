package org.example.dao;

import org.example.models.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDAO {
    public long insertBook(Book book, Connection conn) throws SQLException {
        String sql = "INSERT INTO books(title, author, isbn, is_loaned, is_active) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setBoolean(4, false);
            ps.setBoolean(5, true);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se generó ID para el libro");
    }

    public List<Book> listActive(Connection conn) throws SQLException {
        String sql = "SELECT id, title, author, isbn, is_loaned, is_active FROM books WHERE is_active=TRUE ORDER BY id";

        try (PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            List<Book> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Optional<Book> findActiveByTitle(String title, Connection conn) throws SQLException {
        String sql = "SELECT id, title, author, isbn, is_loaned, is_active FROM books " +
                "WHERE LOWER(title)=LOWER(?) AND is_active=TRUE";

        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, title);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return  Optional.empty();
            }
        }
    }

    public Optional<Book> findInactiveByTitle(String title, Connection conn) throws SQLException {
        String sql = "SELECT id, title, author, isbn, is_loaned, is_active FROM books " +
                "WHERE LOWER(title)=LOWER(?) AND is_active=FALSE";

        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, title);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return  Optional.empty();
            }
        }
    }

    public void setLoaned(long id, boolean loaned, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE books SET is_loaned=? WHERE id=?")) {
            ps.setBoolean(1, loaned);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public void deactivate(long id, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE books SET is_active=FALSE WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public void reactivate(long id, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE books SET is_active=TRUE WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Book map(ResultSet rs) throws SQLException {
        return new Book(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("isbn"),
                rs.getBoolean("is_loaned"),
                rs.getBoolean("is_active")
        );
    }

}
