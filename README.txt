GAME COLLECTION
Programming Principles coursework
Kristian Kosev - Faculty number: 24180121

Java Swing application using one MS SQL Server table, dbo.games.
Topic: a game collection, different from the sample bookshop.

START
1. Extract the complete ZIP.
2. Start run.bat with Java 8 or newer. Keep lib and db.properties beside
   GameCollection.jar. Use build.bat with a JDK to rebuild from source.
3. This PC uses SQLEXPRESS, localhost, TCP port 56439 and Windows sign-in.
   Database > Connection lets you change host, port, database and sign-in.
   Leave "Use my Windows account" checked for Windows authentication.
   The Microsoft native authentication libraries for x64/x86 are included.
   For an existing SQL login, uncheck it and enter username and password.
   Passwords are used only for the current session.
4. On first use, choose Database > Create database / table. Existing rows
   are preserved. Your account needs permission to create the database,
   or an administrator can run sql/setup.sql first.
5. Choose Data > Display / Refresh to load the table.

FEATURES
File > Exit.
Data > Add game (INSERT): title, platform, genre, release year, EUR price.
Data > Display / Refresh (SELECT): load stored rows into a sortable table.
Data > Delete selected (DELETE): confirm deletion of the selected record.
Help > About: project topic, full name and faculty number.

SQL Server must be running with TCP/IP enabled. SQLEXPRESS currently uses
port 56439. This is a dynamic port and can change after a server restart;
if it changes, update Database > Connection or db.properties.

SOURCE
src/GameCollection.java: window, menus, forms and events.
src/GameDatabase.java: JDBC connection and database operations.
src/Game.java: fields and validation.
src/GameTableModel.java: read-only table model.
sql/setup.sql: database and table creation script.

DEPENDENCIES
Microsoft JDBC Driver for SQL Server 13.6.3, Java 8 edition.
The official driver and native authentication libraries are in lib.
See THIRD_PARTY_NOTICES.txt and MICROSOFT_JDBC_LICENSE.txt.

VERIFICATION
Live INSERT, SELECT, persistence across closing/reopening, and DELETE
were successfully checked on this PC. See verification.txt for scope.

SUBMISSION REQUIREMENTS (LECTURER EMAIL, 3 DECEMBER 2026)
Record a 30-60 second demonstration showing all interfaces and operations.
Publish a public GitHub repository using the university email address.
Email group, full name, faculty number, repository link and accessible
video link to the lecturer. Deadline: 17 December 2026, 17:30.
This package has not been submitted.
