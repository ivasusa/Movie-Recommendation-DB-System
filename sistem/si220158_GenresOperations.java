package sistem;

import rs.ac.bg.etf.sab.operations.GenresOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class si220158_GenresOperations implements GenresOperations {

    @Override
    public Integer addGenre(String name) {
        if (name == null || name.isEmpty()) return null;

        String checkSql = "SELECT Id FROM Genres WHERE LOWER(Name) = LOWER(?)";
        String insertSql = "INSERT INTO Genres (Name) VALUES (?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, name);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) return null;
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, name);
                int affected = insertStmt.executeUpdate();
                if (affected == 0) return null;

                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
        }

        return null;
    }

    @Override
    public Integer updateGenre(Integer id, String newName) {
        if (id == null || newName == null || newName.isEmpty()) return null;

        String checkIdSql = "SELECT Id FROM Genres WHERE Id = ?";
        String checkNameSql = "SELECT Id FROM Genres WHERE LOWER(Name) = LOWER(?)";
        String updateSql = "UPDATE Genres SET Name = ? WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection()) {

            try (PreparedStatement checkStmt = conn.prepareStatement(checkIdSql)) {
                checkStmt.setInt(1, id);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) return null;
                }
            }

            try (PreparedStatement checkNameStmt = conn.prepareStatement(checkNameSql)) {
                checkNameStmt.setString(1, newName);
                try (ResultSet rs = checkNameStmt.executeQuery()) {
                    if (rs.next()) return null;
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newName);
                updateStmt.setInt(2, id);
                int affected = updateStmt.executeUpdate();
                if (affected == 0) return null;
                return id;
            }

        } catch (SQLException e) {
            return null;
        }
    }

    @Override
    public Integer removeGenre(Integer id) {
        if (id == null) return null;

        String checkSql = "SELECT Id FROM Genres WHERE Id = ?";
        String deleteSql = "DELETE FROM Genres WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection()) {

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, id);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) return null;
                }
            }

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, id);
                int affected = deleteStmt.executeUpdate();
                if (affected == 0) return null;
                return id;
            }

        } catch (SQLException e) {
            return null;
        }
    }

    @Override
    public boolean doesGenreExist(String name) {
        if (name == null) return false;

        String query = "SELECT Id FROM Genres WHERE LOWER(Name) = LOWER(?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if( rs.next()) {return true;}
                else {return false;}
            }

        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public Integer getGenreId(String name) {
        if (name == null || name.isEmpty()) return null;

        String query = "SELECT Id FROM Genres WHERE LOWER(Name) = LOWER(?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("Id");
            }

        } catch (SQLException e) {
        }

        return null;
    }

    @Override
    public List<Integer> getAllGenreIds() {
        List<Integer> genreIds = new ArrayList<>();
        String query = "SELECT Id FROM Genres ORDER BY Id";

        try (Connection conn = DB.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) genreIds.add(rs.getInt("Id"));

        } catch (SQLException e) {
        }

        return genreIds;
    }
}
