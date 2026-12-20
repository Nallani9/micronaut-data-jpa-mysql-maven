# Micronaut Data JPA with MySQL

This Java 21 and Micronaut 4.10.26 sample reads one row from MySQL using
Hibernate and Micronaut Data. The existing HTTP route is `GET /genres/{id}`.

## Build and test

Run the wrapper from this directory with a JDK 21 or newer. The first run
downloads Maven and the project dependencies. On macOS or Linux, install
`unzip` and either `sha256sum` or `shasum` so the wrapper can verify and
extract the Maven ZIP.

- Windows PowerShell — `.\mvnw.cmd clean verify`
- Linux or macOS — `sh ./mvnw clean verify`

Tests start an embedded HTTP server and use an in-memory H2 database in
MySQL compatibility mode. They cover a saved record, an unknown ID and a
malformed ID. They require neither MySQL nor Docker.

## Prepare MySQL

The application does not create or modify tables on startup. This sample
now connects to MySQL and does not transfer data from PostgreSQL.

For an optional disposable MySQL server, set `JDBC_PASSWORD` in your shell
first. Start the following in a separate terminal with the same variable set.
The container is removed when stopped.

```sh
docker run --rm --name genres-mysql -p 127.0.0.1:3306:3306 -e MYSQL_DATABASE=sri -e MYSQL_USER=nallani -e MYSQL_PASSWORD="$JDBC_PASSWORD" -e MYSQL_RANDOM_ROOT_PASSWORD=yes mysql:8.4
```

Once MySQL is ready, connect with `docker exec -it genres-mysql mysql -u nallani -p sri`,
or open a MySQL client connected to an existing development database.
Run this SQL once in an empty sample database. For an existing table, verify
the column types and use an existing ID for the request below.

```sql
CREATE TABLE nallani (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(255),
    name VARCHAR(255),
    city VARCHAR(255)
);

INSERT INTO nallani (code, name, city)
VALUES ('RDU', 'Raleigh Durham Airport', 'Raleigh');

SELECT LAST_INSERT_ID();
```

## Run

| Environment variable | Default |
| --- | --- |
| `JDBC_URL` | `jdbc:mysql://localhost:3306/sri` |
| `JDBC_USER` | `nallani` |
| `JDBC_PASSWORD` | Required |

Set the password in the shell that starts the application. Supply the
credentials for the account that has read access to the table.

PowerShell 7

```powershell
$env:JDBC_PASSWORD = Read-Host 'MySQL password' -MaskInput
.\mvnw.cmd mn:run
```

Bash

```bash
read -rsp 'MySQL password: ' JDBC_PASSWORD
export JDBC_PASSWORD
sh ./mvnw mn:run
```

From another terminal, replace `1` with the ID returned by MySQL.

```sh
curl -i http://localhost:8080/genres/1
```

A successful request returns HTTP 200 with JSON like this.

```json
{"id":1,"code":"RDU","name":"Raleigh Durham Airport","city":"Raleigh"}
```

A missing row returns HTTP 404. An ID that cannot be parsed as a signed
64-bit integer returns HTTP 400.
