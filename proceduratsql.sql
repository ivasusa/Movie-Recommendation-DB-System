USE [MovieSystem]
GO

/****** Object:  StoredProcedure [dbo].[SP_REWARD_USER_]    Script Date: 16-Oct-25 10:42:11 PM ******/
SET ANSI_NULLS ON
GO

SET QUOTED_IDENTIFIER ON
GO


CREATE   PROCEDURE [dbo].[SP_REWARD_USER_]
    @UserId INT,
    @MovieId INT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @NumRated INT;
    SELECT @NumRated = COUNT(*) FROM Ratings WHERE UserId = @UserId;

    IF @NumRated < 10 RETURN;

    DECLARE @GenreId INT;
    DECLARE genre_cursor CURSOR FOR
        SELECT GenreId FROM MovieGenres WHERE MovieId = @MovieId;

    OPEN genre_cursor;
    FETCH NEXT FROM genre_cursor INTO @GenreId;

    WHILE @@FETCH_STATUS = 0
    BEGIN
       
        DECLARE @UserGenreAvg DECIMAL(10,3);
        SELECT @UserGenreAvg = AVG(R.Rating)
        FROM Ratings R
        JOIN MovieGenres MG ON R.MovieId = MG.MovieId
        WHERE R.UserId = @UserId AND MG.GenreId = @GenreId;

        IF @UserGenreAvg >= 8
        BEGIN
            DECLARE @GlobalAvg DECIMAL(10,3);
            SELECT @GlobalAvg = AVG(R2.Rating)
            FROM Ratings R2
            WHERE R2.MovieId = @MovieId AND R2.UserId <> @UserId;

            IF @GlobalAvg < 6
            BEGIN
                UPDATE Users SET NumRewards = NumRewards + 1 WHERE Id = @UserId;
            END
        END

        FETCH NEXT FROM genre_cursor INTO @GenreId;
    END

    CLOSE genre_cursor;
    DEALLOCATE genre_cursor;
END;
GO


