package sistem;

import rs.ac.bg.etf.sab.operations.UsersOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class si220158_UsersOperations implements UsersOperations {
    @Override
    public Integer addUser(String username) {
        if (username == null || username.isEmpty()) return null;

        String checkSql = "SELECT Id FROM Users WHERE LOWER(Username) = LOWER(?)";
        String insertSql = "INSERT INTO Users (Username) VALUES (?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) return null;
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, username);
                int affected = insertStmt.executeUpdate();
                if (affected == 0) return null;

                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1); }
            }

        } catch (SQLException e) {
        }

        return null;
    }


    @Override
    public Integer updateUser(Integer id, String newUsername) {
        if (id == null || newUsername == null || newUsername.isEmpty()) return null;

        String checkSql = "SELECT Id FROM Users WHERE Id = ?";
        String updateSql = "UPDATE Users SET Username = ? WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) return null;
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newUsername);
                updateStmt.setInt(2, id);
                int affected = updateStmt.executeUpdate();
                if (affected > 0) return id;
            }

        } catch (SQLException e) {
        }

        return null;
    }


    @Override
    public Integer removeUser(Integer id) {
        if (id == null) return null;

        String checkSql = "SELECT Id FROM Users WHERE Id = ?";
        String deleteSql = "DELETE FROM Users WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) return null;
            }

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, id);
                int affected = deleteStmt.executeUpdate();
                if (affected > 0) return id;
            }

        } catch (SQLException e) {
        }

        return null;
    }


    @Override
    public boolean doesUserExist(String username) {
        if (username == null || username.isEmpty()) return false;

        String sql = "SELECT Id FROM Users WHERE LOWER(Username) = LOWER(?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
        }

        return false;
    }


    @Override
    public Integer getUserId(String username) {
        if (username == null || username.isEmpty()) return null;

        String sql = "SELECT Id FROM Users WHERE LOWER(Username) = LOWER(?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Id");
                }
            }

        } catch (SQLException e) {
        }

        return null;
    }


    @Override
    public List<Integer> getAllUserIds() {
        List<Integer> userIds = new java.util.ArrayList<>();
        String sql = "SELECT Id FROM Users";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                userIds.add(rs.getInt("Id"));
            }

        } catch (SQLException e) {
        }

        return userIds;
    }


    @Override
    public List<Integer> getRecommendedMoviesFromFavoriteGenres(Integer userId) {
        if (userId == null) return List.of();

        String favoriteGenresSql = """
        -- Dohvata žanrove gde je prosečna ocena korisnika >= 8
        SELECT mg.GenreId
        FROM MovieGenres mg
        JOIN Ratings r ON mg.MovieId = r.MovieId
        WHERE r.UserId = ?
        GROUP BY mg.GenreId
        HAVING AVG(r.Rating) >= 8
    """;

        String recommendedMoviesSql = """
        SELECT m.Id, AVG(r2.Rating) as avgRating, COUNT(r2.Rating) as numRatings
        FROM Movies m
        JOIN MovieGenres mg ON m.Id = mg.MovieId
        LEFT JOIN Ratings r2 ON m.Id = r2.MovieId
        WHERE mg.GenreId IN (%s) 
          AND m.Id NOT IN (SELECT MovieId FROM Ratings WHERE UserId = ?)
          AND m.Id NOT IN (SELECT MovieId FROM WatchlistMovies wm JOIN Watchlists w ON wm.WatchlistId = w.Id WHERE w.UserId = ?)
        GROUP BY m.Id
        HAVING (COUNT(r2.Rating) >= 4 AND AVG(r2.Rating) >= 7.5) OR (COUNT(r2.Rating) < 4 AND AVG(r2.Rating) >= 9)
        ORDER BY AVG(r2.Rating) DESC, m.Id ASC
    """;

        try (Connection conn = DB.getInstance().getConnection()) {
            List<Integer> favoriteGenres = new ArrayList<>();
            try (PreparedStatement stmt = conn.prepareStatement(favoriteGenresSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        favoriteGenres.add(rs.getInt(1));
                    }
                }
            }

            if (favoriteGenres.isEmpty()) return List.of();

            String inClause = favoriteGenres.stream().map(String::valueOf).collect(Collectors.joining(","));
            String finalSql = String.format(recommendedMoviesSql, inClause);

            List<Integer> recommended = new ArrayList<>();
            try (PreparedStatement stmt = conn.prepareStatement(finalSql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        recommended.add(rs.getInt("Id"));
                    }
                }
            }

            return recommended;

        } catch (SQLException e) {
            return List.of();
        }
    }


    @Override
    public Integer getRewards(Integer userId) {
        if (userId == null) return 0;

        String sql = "SELECT NumRewards FROM Users WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("NumRewards");
                }
            }

        } catch (SQLException e) {
        }

        return 0;
    }

    @Override
    public List<String> getThematicSpecializations(Integer userId) {
        if (userId == null) return List.of();

        String sql = """
        SELECT t.Name
        FROM Tags t
        JOIN MovieTags mt ON t.Id = mt.TagId
        JOIN Ratings r ON mt.MovieId = r.MovieId
        WHERE r.UserId = ? AND r.Rating >= 8
        GROUP BY t.Name
        HAVING COUNT(*) >= 2
    """;

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<String> specializations = new ArrayList<>();
                while (rs.next()) {
                    specializations.add(rs.getString("Name"));
                }
                return specializations;
            }

        } catch (SQLException e) {
        }

        return List.of();
    }

    @Override
    public String getUserDescription(Integer userId) {
        if (userId == null) return "undefined";

        String sql = """
        SELECT 
            COUNT(DISTINCT r.MovieId) AS NumMovies,
            COUNT(DISTINCT mt.TagId) AS NumTags
        FROM Ratings r
        LEFT JOIN MovieTags mt ON r.MovieId = mt.MovieId
        WHERE r.UserId = ?
    """;

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int numMovies = rs.getInt("NumMovies");
                    int numTags = rs.getInt("NumTags");

                    if (numMovies < 10) return "undefined";
                    else if (numTags >= 10) return "curious";
                    else return "focused";
                }
            }

        } catch (SQLException e) {
        }

        return "undefined";
    }

}
