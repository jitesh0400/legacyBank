# Legacy Bank Backend Plan

## Objective

Create a dummy backend application named `legacy-bank` that looks and feels like an old Java banking system. The primary purpose is code review practice, legacy modernization assessment, and refactoring exercises.

This application is not intended for production use. It should deliberately use older Java backend patterns while still being runnable and easy to inspect.

## Application Summary

`legacy-bank` will expose backend APIs for common banking operations:

- Search a customer
- Show customer details
- Transfer money between accounts
- Check account balance

The application should be written in an intentionally legacy Java style, using older frameworks, verbose layering, XML configuration, mutable model objects, raw JDBC, and minimal modern abstractions.

## Recommended Legacy Stack

- Java 7 or Java 8 style code
- Maven project packaged as a WAR
- Servlet 3.x
- Spring MVC 3.x or 4.x with XML configuration
- JDBC with `JdbcTemplate` or raw `java.sql.Connection`
- HSQLDB 2.x embedded database in file mode for dummy data
- Apache Tomcat 7 or 8 compatible deployment
- Log4j 1.x style logging or simple `System.out.println` in selected areas for review discussion
- JUnit 4 for tests

Avoid:

- Spring Boot
- Java records
- Lombok
- JPA/Hibernate unless intentionally configured in an old XML-heavy style
- Reactive programming
- Dependency injection annotations everywhere
- Modern REST conventions that hide the legacy character of the code

## High-Level Architecture

Use a traditional layered architecture:

```text
legacy-bank
  src/main/java
    com.legacybank
      controller
      service
      dao
      model
      dto
      util
      exception
  src/main/resources
    applicationContext.xml
    database.properties
    log4j.properties
    schema.sql
    data.sql
  src/main/webapp
    WEB-INF
      web.xml
      dispatcher-servlet.xml
```

## Main Modules

### Controller Layer

Expose HTTP endpoints using old Spring MVC controllers or plain servlets.

Suggested controllers:

- `CustomerController`
- `AccountController`
- `TransferController`

Controller style should be intentionally verbose:

- Manual request parameter extraction
- Manual validation logic
- Explicit `try/catch` blocks
- DTO mapping inside the controller or service
- Inconsistent response handling in a few places for review purposes

### Service Layer

Suggested services:

- `CustomerService`
- `AccountService`
- `TransferService`

Service responsibilities:

- Coordinate DAO calls
- Validate business rules
- Check account status
- Check available balance
- Create transfer records
- Update source and destination balances

Legacy traits to include:

- Large service methods
- Some duplicated validation
- Checked exceptions
- Mutable objects passed between layers
- Transaction handling that is either manual or XML-configured

### DAO Layer

Suggested DAOs:

- `CustomerDao`
- `AccountDao`
- `TransferDao`

DAO style:

- Use JDBC queries directly
- Use manual row mapping
- Keep SQL strings in Java classes
- Use legacy date handling with `java.util.Date` or `java.sql.Timestamp`
- Use some inconsistent naming between database columns and Java fields

## API Plan

Base path:

```text
/legacy-bank/api
```

### 1. Search Customer

Endpoint:

```http
GET /legacy-bank/api/customers/search?name={name}&phone={phone}&customerId={customerId}
```

Purpose:

Search customers using one or more optional parameters.

Response example:

```json
{
  "status": "SUCCESS",
  "customers": [
    {
      "customerId": "CUST1001",
      "firstName": "Ravi",
      "lastName": "Sharma",
      "phone": "9999999999",
      "status": "ACTIVE"
    }
  ]
}
```

Review opportunities:

- SQL query construction
- Handling empty search parameters
- Input trimming and validation
- Potential duplicate search logic
- Response consistency

### 2. Show Customer Details

Endpoint:

```http
GET /legacy-bank/api/customers/{customerId}
```

Purpose:

Return full customer profile and linked accounts.

Response example:

```json
{
  "status": "SUCCESS",
  "customer": {
    "customerId": "CUST1001",
    "firstName": "Ravi",
    "lastName": "Sharma",
    "email": "ravi@example.com",
    "phone": "9999999999",
    "address": "Pune",
    "status": "ACTIVE",
    "accounts": [
      {
        "accountNumber": "10000001",
        "accountType": "SAVINGS",
        "balance": 50000.00,
        "currency": "INR"
      }
    ]
  }
}
```

Review opportunities:

- Large DTOs
- Sensitive field exposure
- Account ownership checks
- Null handling
- Error response consistency

### 3. Check Balance

Endpoint:

```http
GET /legacy-bank/api/accounts/{accountNumber}/balance
```

Purpose:

Return the available balance for an account.

Response example:

```json
{
  "status": "SUCCESS",
  "accountNumber": "10000001",
  "availableBalance": 50000.00,
  "currency": "INR",
  "lastUpdated": "2026-06-14 10:30:00"
}
```

Review opportunities:

- Monetary data type choice
- Balance visibility rules
- Account status checks
- Date formatting
- Missing authentication boundary

### 4. Transfer Money

Endpoint:

```http
POST /legacy-bank/api/transfers
```

Request example:

```json
{
  "fromAccount": "10000001",
  "toAccount": "10000002",
  "amount": 2500.00,
  "remarks": "Rent payment"
}
```

Response example:

```json
{
  "status": "SUCCESS",
  "transactionId": "TXN900001",
  "message": "Transfer completed successfully"
}
```

Business rules:

- Source account must exist
- Destination account must exist
- Both accounts must be active
- Amount must be greater than zero
- Source account must have sufficient balance
- Transfer should create a transaction record
- Source balance should decrease
- Destination balance should increase

Review opportunities:

- Transaction management
- Race conditions during balance updates
- Missing idempotency key
- Amount validation
- Floating point money mistakes if `double` is used
- Partial update failure handling
- Repeated code between validation and DAO layers

## Database Plan

Use a lightweight old-style embedded relational database.

Recommended database:

- HSQLDB 2.x in file mode
- JDBC URL example: `jdbc:hsqldb:file:data/legacybankdb`
- Driver class: `org.hsqldb.jdbcDriver`
- Schema initialized from `schema.sql`
- Dummy records initialized from `data.sql`

Why HSQLDB:

- It was commonly used in older Java applications and integration tests
- It is lightweight and easy to bundle with a WAR-style demo
- It works well with plain JDBC and XML-configured Spring datasources
- It gives the app a more legacy feel than a modern default database choice

Acceptable alternative:

- Apache Derby embedded database, if an even more old-enterprise Java feel is preferred

Use simple relational tables.

### CUSTOMER

Columns:

- `CUSTOMER_ID`
- `FIRST_NAME`
- `LAST_NAME`
- `EMAIL`
- `PHONE`
- `ADDRESS`
- `STATUS`
- `CREATED_DATE`

### ACCOUNT

Columns:

- `ACCOUNT_NUMBER`
- `CUSTOMER_ID`
- `ACCOUNT_TYPE`
- `BALANCE`
- `CURRENCY`
- `STATUS`
- `LAST_UPDATED`

### TRANSACTION_HISTORY

Columns:

- `TRANSACTION_ID`
- `FROM_ACCOUNT`
- `TO_ACCOUNT`
- `AMOUNT`
- `CURRENCY`
- `REMARKS`
- `STATUS`
- `CREATED_DATE`

## Dummy Seed Data

Include a small dataset:

- 5 active customers
- 1 inactive customer
- 8 accounts
- At least 1 account with low balance
- At least 1 inactive account
- A few historical transfer records

This allows reviewers to test success paths and failure paths quickly.

## Intentional Legacy Code Characteristics

The application should include realistic old-code smells for review:

- XML-heavy configuration
- Long controller and service methods
- Manual DTO mapping
- Manual input validation
- SQL embedded in DAO classes
- Inconsistent naming conventions
- Mutable model objects with getters and setters
- Utility classes with static methods
- Broad exception handling
- Mixed response formats
- Minimal automated tests
- Some duplicated validation logic
- Old date/time APIs
- Weak separation between controller, service, and DAO responsibilities

Do not make the code broken everywhere. The application should run, but it should contain enough legacy patterns to make code review meaningful.

## Suggested Package Structure

```text
com.legacybank.controller
  CustomerController.java
  AccountController.java
  TransferController.java

com.legacybank.service
  CustomerService.java
  AccountService.java
  TransferService.java

com.legacybank.dao
  CustomerDao.java
  AccountDao.java
  TransferDao.java

com.legacybank.model
  Customer.java
  Account.java
  TransactionHistory.java

com.legacybank.dto
  CustomerSearchResponse.java
  CustomerDetailsResponse.java
  BalanceResponse.java
  TransferRequest.java
  TransferResponse.java

com.legacybank.exception
  BankException.java
  CustomerNotFoundException.java
  InsufficientBalanceException.java

com.legacybank.util
  DateUtil.java
  ResponseUtil.java
  ValidationUtil.java
```

## Implementation Phases

### Phase 1: Project Skeleton

- Create Maven WAR project
- Add old-style Spring MVC dependencies
- Add `web.xml`
- Add `dispatcher-servlet.xml`
- Add `applicationContext.xml`
- Configure HSQLDB embedded datasource

### Phase 2: Database Setup

- Create `schema.sql`
- Create `data.sql`
- Add seed customers, accounts, and transactions
- Add a simple database initializer for HSQLDB

### Phase 3: Core Domain Classes

- Create model classes
- Create request and response DTOs
- Add basic exception classes
- Add utility classes

### Phase 4: DAO Layer

- Implement customer search query
- Implement customer lookup query
- Implement account lookup query
- Implement balance update queries
- Implement transaction insert query

### Phase 5: Service Layer

- Implement customer search service
- Implement customer details service
- Implement balance service
- Implement transfer service
- Add intentionally verbose validation and exception handling

### Phase 6: API Layer

- Implement customer search endpoint
- Implement customer details endpoint
- Implement balance endpoint
- Implement transfer endpoint
- Add basic JSON serialization

### Phase 7: Review Fixtures

- Add sample curl commands
- Add known review notes
- Add basic JUnit 4 tests for only a few paths
- Add README instructions for running on Tomcat

## Example curl Commands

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

## Review Checklist

Use this checklist when reviewing the finished application:

- Are SQL queries safe from injection?
- Are money values handled correctly?
- Is transfer logic atomic?
- Can concurrent transfers corrupt balance?
- Are errors returned consistently?
- Are customer and account ownership checks missing?
- Are sensitive fields exposed?
- Is validation duplicated?
- Are service methods too large?
- Are controllers doing business logic?
- Are exceptions too broad?
- Are tests missing important failure cases?
- Is configuration hard to maintain?
- Which parts should be modernized first?

## Expected Deliverable

The final deliverable should be a runnable dummy Java WAR application named `legacy-bank`, plus documentation showing:

- How to build it
- How to deploy it
- How to initialize dummy data
- How to call each API
- Which legacy review points were intentionally included
