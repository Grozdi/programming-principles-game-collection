# Game Collection

Programming Principles coursework by **Kristian Kosev**, faculty number **24180121**.

A Java Swing desktop application connected to Microsoft SQL Server. It uses a
single `games` table and provides menus and forms for adding, displaying, and
deleting games. Help > About displays the author and project topic.

## Run

1. Install Java 8 or newer and Microsoft SQL Server Express or Developer.
2. Enable SQL Server TCP/IP and find the instance's actual TCP port.
3. Extract the project and run `run.bat` from its folder.
4. Open **Database > Connection** and configure your server and port.
   Windows authentication is selected by default; SQL login is also supported.
5. Choose **Database > Create database / table** once, then **Data > Display / Refresh**.

The account needs permission to create the database, or an administrator can
run `sql/setup.sql` first. The included `db.properties` contains this PC's local
settings. Port `56439` is specific to this installation and may change if the
SQL Server instance assigns a new dynamic port. No password is stored.

## Build

Run `build.bat` with a JDK 8 or newer. The source files are in `src/`.
Microsoft's JDBC JAR and Windows authentication libraries are in `lib/`.

## Verification

Live database creation, INSERT, SELECT, persistence after restarting the app,
and DELETE were verified through the Java GUI against SQL Server 2025 Express.

## Dependencies

Microsoft JDBC Driver for SQL Server 13.6.3. See `MICROSOFT_JDBC_LICENSE.txt`
and `THIRD_PARTY_NOTICES.txt` for the supplied third-party license notices.
