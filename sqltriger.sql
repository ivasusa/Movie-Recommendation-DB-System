USE MovieSystem;
GO

CREATE OR ALTER TRIGGER TR_BLOCK_EXTREME_
ON Ratings
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE 
        @UserId INT,
        @MovieId INT,
        @Rating DECIMAL(10,3);

    SELECT 
        @UserId = i.UserId,
        @MovieId = i.MovieId,
        @Rating = i.Rating
    FROM inserted i;

    IF EXISTS (
        SELECT 1 FROM deleted d
        WHERE d.UserId = @UserId
          AND d.MovieId = @MovieId
          AND d.Rating IN (1,10)
          AND @Rating NOT IN (1,10)
    )
        RETURN;

    IF @Rating NOT IN (1,10)
        RETURN;

    DECLARE 
        @GenreId INT,
        @ExtremeCount INT,
        @NeutralCount INT;

    DECLARE genre_cursor CURSOR LOCAL FAST_FORWARD FOR
        SELECT GenreId FROM MovieGenres WHERE MovieId = @MovieId;

    OPEN genre_cursor;
    FETCH NEXT FROM genre_cursor INTO @GenreId;

    WHILE @@FETCH_STATUS = 0
    BEGIN
        SELECT 
            @ExtremeCount = COUNT(*)
        FROM Ratings R
        JOIN MovieGenres MG ON R.MovieId = MG.MovieId
        WHERE R.UserId = @UserId
          AND MG.GenreId = @GenreId
          AND R.Rating IN (1, 10)
          AND NOT EXISTS (
              SELECT 1 FROM inserted i
              WHERE i.UserId = R.UserId AND i.MovieId = R.MovieId
          );

        SELECT 
            @NeutralCount = COUNT(*)
        FROM Ratings R
        JOIN MovieGenres MG ON R.MovieId = MG.MovieId
        WHERE R.UserId = @UserId
          AND MG.GenreId = @GenreId
          AND R.Rating IN (6,7,8)
          AND NOT EXISTS (
              SELECT 1 FROM inserted i
              WHERE i.UserId = R.UserId AND i.MovieId = R.MovieId
          );

        IF (@ExtremeCount >= 4 AND @NeutralCount < 3)
        BEGIN
            ROLLBACK TRANSACTION;
            CLOSE genre_cursor;
            DEALLOCATE genre_cursor;
            RETURN;
        END

        FETCH NEXT FROM genre_cursor INTO @GenreId;
    END

    CLOSE genre_cursor;
    DEALLOCATE genre_cursor;
END;
GO
