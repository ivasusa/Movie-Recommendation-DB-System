package sistem;

import rs.ac.bg.etf.sab.operations.GeneralOperations;
import rs.ac.bg.etf.sab.operations.GenresOperations;
import rs.ac.bg.etf.sab.operations.MoviesOperations;
import rs.ac.bg.etf.sab.operations.RatingsOperations;
import rs.ac.bg.etf.sab.operations.TagsOperations;
import rs.ac.bg.etf.sab.operations.UsersOperations;
import rs.ac.bg.etf.sab.operations.WatchlistsOperations;
import rs.ac.bg.etf.sab.tests.TestHandler;
import rs.ac.bg.etf.sab.tests.TestRunner;


public class StudentMain {
    public static void main(String[] args) throws Exception {
// Uncomment and change following lines
        GeneralOperations generalOperations = new si220158_GeneralOperations();
        GenresOperations genresOperations = new si220158_GenresOperations();
        MoviesOperations moviesOperations = new si220158_MoviesOperations();
        RatingsOperations ratingsOperation = new si220158_RatingsOperations();
        TagsOperations tagsOperations = new si220158_TagsOperations();
        UsersOperations usersOperations = new si220158_UsersOperations();
        WatchlistsOperations watchlistsOperations = new si220158_WatchlistsOperations();

        TestHandler.createInstance(
                genresOperations,
               moviesOperations,
               ratingsOperation,
                tagsOperations,
                usersOperations,
                watchlistsOperations,
                generalOperations);
        TestRunner.runTests();
    }
}