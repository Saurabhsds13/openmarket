# Local database setup (MySQL)

OpenMarket uses MySQL (see [ADR 0010](adr/0010-use-mysql.md)). This page creates an empty database and a dedicated user so the application and tests can connect.

> Never put a real password in a file that is committed to Git. Replace `<choose-a-password>` below with your own value, and keep that value only in your environment variable.

## 1. Create the database and user

Run these statements in MySQL Workbench or the `mysql` shell, signed in as an administrator such as `root`.

```sql
CREATE DATABASE openmarket CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'openmarket'@'localhost' IDENTIFIED BY '<choose-a-password>';
GRANT ALL PRIVILEGES ON openmarket.* TO 'openmarket'@'localhost';
FLUSH PRIVILEGES;
```

The user can reach only the `openmarket` database. Flyway creates all tables when the application starts.

## 2. Give the password to the application

The application reads `OPENMARKET_DB_PASSWORD` from the environment. It has no default on purpose, so it cannot start with a blank password.

Permanent, for your Windows account (PowerShell). Open a new terminal or restart your IDE afterwards:

```powershell
[Environment]::SetEnvironmentVariable('OPENMARKET_DB_PASSWORD','<choose-a-password>','User')
```

For the current terminal only:

```powershell
$env:OPENMARKET_DB_PASSWORD = '<choose-a-password>'
```

Optional settings, with these defaults (see [.env.example](../.env.example)):

| Variable | Default |
|---|---|
| `OPENMARKET_DB_URL` | `jdbc:mysql://localhost:3306/openmarket?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true` |
| `OPENMARKET_DB_USERNAME` | `openmarket` |

Check that the variable is set without printing it:

```powershell
[bool][Environment]::GetEnvironmentVariable('OPENMARKET_DB_PASSWORD','User')
```

## 3. Verify

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.10"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -f backend test
```

Then, in Workbench:

```sql
USE openmarket;
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
```

Each applied migration appears as one row with `success = 1`.

## Change the password

```sql
ALTER USER 'openmarket'@'localhost' IDENTIFIED BY '<new-password>';
```

Then update `OPENMARKET_DB_PASSWORD` the same way as in step 2. If a password was ever committed to Git, change it. Deleting the file does not remove it from Git history.

## Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `Error Code: 1396. Operation CREATE USER failed` | The user already exists. Use `ALTER USER` to reset the password, or `DROP USER IF EXISTS 'openmarket'@'localhost';` and create it again. |
| `Access denied for user 'openmarket'` | The password in the environment variable differs from the one in MySQL. Passwords are case-sensitive. |
| `Unknown database 'openmarket'` | Run the `CREATE DATABASE` statement from step 1. |
| `Could not resolve placeholder 'OPENMARKET_DB_PASSWORD'` | The variable is not set in the terminal or IDE that started the build. Set it and restart that program. |
| Connection refused | The `MySQL80` Windows service is not running. Start it from Services. |
| Tests fail on `strictSqlModeIsOn` | The server's `sql_mode` lacks `STRICT_TRANS_TABLES`. Restore the default mode. |

## Later: Docker

When Docker Desktop is installed, a Docker Compose file will run MySQL in a container, and Testcontainers will start a throwaway database for tests. This page will then describe both options.
