# legacy-bank

Dummy old-style Java banking backend for code review and modernization practice.

## What It Does

The application exposes APIs for:

- Searching customers
- Viewing customer details
- Checking account balance
- Transferring money between accounts

The code is intentionally legacy-flavored: XML configuration, WAR packaging, Spring MVC 4, JDBC DAOs, mutable JavaBeans, static utility helpers, checked exceptions, and simple HSQLDB bootstrapping.

## Stack

- Java 8 source style
- Maven
- WAR packaging
- Servlet 3.1
- Spring MVC 4.3
- Spring JDBC
- HSQLDB embedded file database
- Log4j 1.x
- JUnit 4

## Build

```bash
mvn clean package
```

The WAR is created at:

```text
target/legacy-bank.war
```

## Deploy

Deploy `target/legacy-bank.war` to Tomcat 7 or Tomcat 8.

The app initializes the embedded HSQLDB database from:

```text
src/main/resources/schema.sql
src/main/resources/data.sql
```

Default database location:

```text
data/legacybankdb
```

## API Base URL

```text
http://localhost:8080/legacy-bank/api
```

## Sample Requests

Search customer:

```bash
curl "http://localhost:8080/legacy-bank/api/customers/search?name=Ravi"
```

Show customer details:

```bash
curl "http://localhost:8080/legacy-bank/api/customers/CUST1001"
```

Check balance:

```bash
curl "http://localhost:8080/legacy-bank/api/accounts/10000001/balance"
```

Transfer money:

```bash
curl -X POST "http://localhost:8080/legacy-bank/api/transfers" \
  -H "Content-Type: application/json" \
  -d '{"fromAccount":"10000001","toAccount":"10000002","amount":2500.00,"remarks":"Rent payment"}'
```

## Seed Data

Useful accounts:

- `10000001`: active account with sufficient balance
- `10000002`: active account
- `10000007`: active low-balance account
- `10000008`: inactive account

Useful customers:

- `CUST1001`: active customer
- `CUST1002`: active customer
- `CUST1006`: inactive customer

## Intentional Review Points

This app deliberately includes several legacy patterns:

- XML-heavy Spring configuration
- WAR deployment
- Old Spring MVC controllers
- Manual request handling
- Manual DTO and row mapping
- JDBC SQL in DAO classes
- Dynamic SQL in customer search
- Broad exception handling
- Static utility classes
- Mutable JavaBeans
- Old date/time APIs
- Minimal test coverage
- Missing authentication and authorization

The goal is not perfect code. The goal is runnable code that creates meaningful review discussion.
