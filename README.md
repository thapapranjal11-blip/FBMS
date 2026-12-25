# Football Management System

Apply src/main/resources/schema.sql to MySQL for a new installation.
Set FBMS_DB_URL (the JDBC connection URL), FBMS_DB_USERNAME and FBMS_DB_PASSWORD in the environment before launching com.fms.WebServerMain or com.fms.Main.
Keep credentials outside the repository.

FBMS defaults to root at 127.0.0.1:3306/football_management. For these defaults
only, the Git-ignored .env.mysql-password file in the project root can contain
the password alone when FBMS_DB_PASSWORD is unset.

Run tests with `mvn test`.
