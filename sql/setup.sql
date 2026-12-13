-- Microsoft SQL Server. Run the entire script in SQL Server Management Studio.
-- Existing database, table and records are preserved.
USE master;
GO
IF DB_ID(N'GameCollection') IS NULL
    CREATE DATABASE GameCollection;
GO
USE GameCollection;
GO
IF OBJECT_ID(N'dbo.games', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.games (
        id INT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(150) NOT NULL CHECK (LEN(LTRIM(RTRIM(title))) > 0),
        platform NVARCHAR(50) NOT NULL CHECK (LEN(LTRIM(RTRIM(platform))) > 0),
        genre NVARCHAR(50) NOT NULL CHECK (LEN(LTRIM(RTRIM(genre))) > 0),
        release_year SMALLINT NOT NULL CHECK (release_year BETWEEN 1970 AND 2100),
        price DECIMAL(8,2) NOT NULL CHECK (price >= 0)
    );
END;
GO
