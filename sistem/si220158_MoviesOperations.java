package sistem;

import rs.ac.bg.etf.sab.operations.MoviesOperations;

import java.sql.*;
import java.util.List;

public class si220158_MoviesOperations implements MoviesOperations {

    @Override
    public Integer addMovie(String title, Integer genreId, String director) {
        if (title == null || title.isEmpty() || director == null || director.isEmpty() || genreId == null)
            return null;

        String checkGenreSql = "SELECT Id FROM Genres WHERE Id = ?";
        String checkDuplicateSql = "SELECT m.Id FROM Movies m " +
                "JOIN MovieGenres mg ON m.Id = mg.MovieId " +
                "WHERE m.Title = ? AND m.Director = ? AND mg.GenreId = ?";
        String insertMovieSql = "INSERT INTO Movies (Title, Director) VALUES (?, ?)";
        String insertLinkSql = "INSERT INTO MovieGenres (MovieId, GenreId) VALUES (?, ?)";

        try (Connection conn = DB.getInstance().getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement checkGenre = conn.prepareStatement(checkGenreSql)) {
                checkGenre.setInt(1, genreId);
                try (ResultSet rs = checkGenre.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                }
            }

            try (PreparedStatement checkDup = conn.prepareStatement(checkDuplicateSql)) {
                checkDup.setString(1, title);
                checkDup.setString(2, director);
                checkDup.setInt(3, genreId);
                try (ResultSet rs = checkDup.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        return null;
                    }
                }
            }
            Integer movieId = null;
            try (PreparedStatement insertMovie = conn.prepareStatement(insertMovieSql, Statement.RETURN_GENERATED_KEYS)) {
                insertMovie.setString(1, title);
                insertMovie.setString(2, director);
                int affected = insertMovie.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return null;
                }
                try (ResultSet keys = insertMovie.getGeneratedKeys()) {
                    if (keys.next()) {
                        movieId = keys.getInt(1);
                    } else {
                        conn.rollback();
                        return null;
                    }
                }
            }

            try (PreparedStatement insertLink = conn.prepareStatement(insertLinkSql)) {
                insertLink.setInt(1, movieId);
                insertLink.setInt(2, genreId);
                insertLink.executeUpdate();
            }

            conn.commit();
            return movieId;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }


    @Override
    public Integer updateMovieTitle(Integer id, String newTitle) {
        if (id == null || newTitle == null || newTitle.isEmpty()) return null;

        String checkSql = "SELECT Id FROM Movies WHERE Id = ?";
        String updateSql = "UPDATE Movies SET Title = ? WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) return null;
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newTitle);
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
    public Integer addGenreToMovie(Integer movieId, Integer genreId) {
        if (movieId == null || genreId == null) return null;

        String checkMovieSql = "SELECT Id FROM Movies WHERE Id = ?";
        String checkGenreSql = "SELECT Id FROM Genres WHERE Id = ?";
        String checkLinkSql = "SELECT * FROM MovieGenres WHERE MovieId = ? AND GenreId = ?";
        String insertLinkSql = "INSERT INTO MovieGenres (MovieId, GenreId) VALUES (?, ?)";

        try (Connection conn = DB.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkMovie = conn.prepareStatement(checkMovieSql)) {
                checkMovie.setInt(1, movieId);
                try (ResultSet rs = checkMovie.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                }
            }

            try (PreparedStatement checkGenre = conn.prepareStatement(checkGenreSql)) {
                checkGenre.setInt(1, genreId);
                try (ResultSet rs = checkGenre.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                }
            }

            try (PreparedStatement checkLink = conn.prepareStatement(checkLinkSql)) {
                checkLink.setInt(1, movieId);
                checkLink.setInt(2, genreId);
                try (ResultSet rs = checkLink.executeQuery()) {
                    if (rs.next()) {
                        conn.rollback();
                        return null;
                    }
                }
            }

            try (PreparedStatement insertLink = conn.prepareStatement(insertLinkSql)) {
                insertLink.setInt(1, movieId);
                insertLink.setInt(2, genreId);
                insertLink.executeUpdate();
            }

            conn.commit();
            return movieId;

        } catch (SQLException e) {
            return null;
        }
    }


    @Override
    public Integer removeGenreFromMovie(Integer movieId, Integer genreId) {
        if (movieId == null || genreId == null) return null;

        String checkLinkSql = "SELECT * FROM MovieGenres WHERE MovieId = ? AND GenreId = ?";
        String deleteLinkSql = "DELETE FROM MovieGenres WHERE MovieId = ? AND GenreId = ?";

        try (Connection conn = DB.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkLink = conn.prepareStatement(checkLinkSql)) {
                checkLink.setInt(1, movieId);
                checkLink.setInt(2, genreId);
                try (ResultSet rs = checkLink.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return null;
                    }
                }
            }
            try (PreparedStatement deleteLink = conn.prepareStatement(deleteLinkSql)) {
                deleteLink.setInt(1, movieId);
                deleteLink.setInt(2, genreId);
                deleteLink.executeUpdate();
            }

            conn.commit();
            return movieId;

        } catch (SQLException e) {
            return null;
        }
    }


    @Override
    public Integer updateMovieDirector(Integer id, String newDirector) {
        if (id == null || newDirector == null || newDirector.isEmpty()) return null;

        String checkSql = "SELECT Id FROM Movies WHERE Id = ?";
        String updateSql = "UPDATE Movies SET Director = ? WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) return null;
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, newDirector);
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
    public Integer removeMovie(Integer id) {
        if (id == null) return null;

        String checkSql = "SELECT Id FROM Movies WHERE Id = ?";
        String deleteMovieTagsSql = "DELETE FROM MovieTags WHERE MovieId = ?";
        String deleteRatingsSql = "DELETE FROM Ratings WHERE MovieId = ?";
        String deleteWatchlistMoviesSql = "DELETE FROM WatchlistMovies WHERE MovieId = ?";
        String deleteMovieGenresSql = "DELETE FROM MovieGenres WHERE MovieId = ?";
        String deleteMovieSql = "DELETE FROM Movies WHERE Id = ?";

        try (Connection conn = DB.getInstance().getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, id);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) return null;
                }
            }

            try (PreparedStatement psTags = conn.prepareStatement(deleteMovieTagsSql)) {
                psTags.setInt(1, id);
                psTags.executeUpdate();
            }

            try (PreparedStatement psRatings = conn.prepareStatement(deleteRatingsSql)) {
                psRatings.setInt(1, id);
                psRatings.executeUpdate();
            }

            try (PreparedStatement psWatchlistMovies = conn.prepareStatement(deleteWatchlistMoviesSql)) {
                psWatchlistMovies.setInt(1, id);
                psWatchlistMovies.executeUpdate();
            }

            try (PreparedStatement psGenres = conn.prepareStatement(deleteMovieGenresSql)) {
                psGenres.setInt(1, id);
                psGenres.executeUpdate();
            }
            try (PreparedStatement deleteMovieStmt = conn.prepareStatement(deleteMovieSql)) {
                deleteMovieStmt.setInt(1, id);
                deleteMovieStmt.executeUpdate();
            }

            conn.commit();
            return id;

        } catch (SQLException e) {
            return null;
        }
    }


    @Override
    public List<Integer> getMovieIds(String title, String director) {
        if ((title == null || title.isEmpty()) && (director == null || director.isEmpty())) {
            return List.of();
        }

        StringBuilder query = new StringBuilder("SELECT Id FROM Movies WHERE 1=1");
        if (title != null && !title.isEmpty()) query.append(" AND LOWER(Title) = LOWER(?)");
        if (director != null && !director.isEmpty()) query.append(" AND LOWER(Director) = LOWER(?)");

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            int index = 1;
            if (title != null && !title.isEmpty()) stmt.setString(index++, title);
            if (director != null && !director.isEmpty()) stmt.setString(index, director);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Integer> ids = new java.util.ArrayList<>();
                while (rs.next()) ids.add(rs.getInt("Id"));
                return ids;
            }

        } catch (SQLException e) {
            return List.of();
        }
    }


    @Override
    public List<Integer> getAllMovieIds() {
        String query = "SELECT Id FROM Movies";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            List<Integer> ids = new java.util.ArrayList<>();
            while (rs.next()) {
                ids.add(rs.getInt("Id"));
            }
            return ids;

        } catch (SQLException e) {
            return List.of();
        }
    }


    @Override
    public List<Integer> getMovieIdsByGenre(Integer genreId) {
        if (genreId == null) return List.of();

        String query = "SELECT MovieId FROM MovieGenres WHERE GenreId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, genreId);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Integer> movieIds = new java.util.ArrayList<>();
                while (rs.next()) {
                    movieIds.add(rs.getInt("MovieId"));
                }
                return movieIds;
            }

        } catch (SQLException e) {
            return List.of();
        }
    }

    @Override
    public List<Integer> getGenreIdsForMovie(Integer movieId) {
        if (movieId == null) return List.of();

        String query = "SELECT GenreId FROM MovieGenres WHERE MovieId = ?";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Integer> genreIds = new java.util.ArrayList<>();
                while (rs.next()) {
                    genreIds.add(rs.getInt("GenreId"));
                }
                return genreIds;
            }

        } catch (SQLException e) {
            return List.of();
        }
    }

    @Override
    public List<Integer> getMovieIdsByDirector(String director) {
        if (director == null || director.isEmpty()) return List.of();

        String query = "SELECT Id FROM Movies WHERE LOWER(Director) = LOWER(?)";

        try (Connection conn = DB.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, director);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Integer> movieIds = new java.util.ArrayList<>();
                while (rs.next()) {
                    movieIds.add(rs.getInt("Id"));
                }
                return movieIds;
            }

        } catch (SQLException e) {
            return List.of();
        }
    }

}
