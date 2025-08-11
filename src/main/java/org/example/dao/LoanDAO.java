package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoanDAO {

    public void createLoan(long bookId, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO loans(book_id, loaned_at) VALUES (?, now())")){
            ps.setLong(1, bookId);
            ps.executeUpdate();
        }
    }

    public void closeActiveLoan(long bookId, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE loans SET returned_at = now() WHERE book_id = ? AND returned_at IS NULL")){
            ps.setLong(1, bookId);
            ps.executeUpdate();
        }
    }

    public boolean hasActiveLoan(long bookId, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM loans WHERE book_id = ? AND returned_at IS NULL")){
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()){
                return rs.next();
            }
        }
    }
}
