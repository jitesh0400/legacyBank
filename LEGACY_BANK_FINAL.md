# Legacy Bank Backend Application

## Purpose

Create a dummy backend application named `legacy-bank` for code review and legacy modernization practice.

The application should behave like an old Java banking backend. It must be runnable, but the code should intentionally follow legacy patterns so reviewers can identify design, security, transaction, and maintainability issues.

## Application Scope

The backend will expose APIs for:

- Searching a customer
- Viewing customer details
- Checking account balance
- Transferring money between accounts

This is not a production banking system. It is a review fixture that simulates an old enterprise Java application.

## Technology Stack

Use old-style Java backend technology:

- Java 7 or Java 8 coding style
- Maven project
- WAR packaging
- Servlet 3.x
- Spring MVC 3.x or 4.x
- XML-based Spring configuration
- JDBC or Spring `JdbcTemplate`
- HSQLDB 2.x embedded file database
- Apache Tomcat 7 or 8 compatible deployment
- Log4j 1.x style logging
- JUnit 4 for limited tests

Avoid modern patterns and frameworks:

- No Spring Boot
- No Java records
- No Lombok
- No reactive programming
- No annotation-heavy modern configuration
- No modern persistence abstraction unless intentionally configured in a legacy style

## Database Technology

Use HSQLDB as the lightweight legacy-style embedded database.

Recommended configuration:

```properties
db.driver=org.hsqldb.jdbcDriver
db.url=jdbc:hsqldb:file:data/legacybankdb
db.username=sa
db.password=
```

Why HSQLDB:

- Common in older Java applications and tests
- Lightweight and easy to bundle
- Works well with plain JDBC
- Fits XML-configured Spring applications
- Feels more legacy than modern embedded database defaults

Optional alternative:

- Apache Derby embedded database

## Project Structure

```text
legacy-bank
  pom.xml
  src/main/java
    com/legacybank
      controller
      service
      dao
      model
      dto
      exception
      util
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

## Packages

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
  AccountNotFoundException.java
  InsufficientBalanceException.java

com.legacybank.util
  DateUtil.java
  ResponseUtil.java
  ValidationUtil.java
```

## API Base Path

```text
/legacy-bank/api
```

## API 1: Search Customer

Endpoint:

```http
GET /legacy-bank/api/customers/search?name={name}&phone={phone}&customerId={customerId}
```

Description:

Search customers by optional search parameters.

Example response:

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

Legacy review points:

- Dynamic SQL construction
- Empty parameter handling
- Duplicate validation logic
- Inconsistent response formatting
- Weak search input validation

## API 2: Show Customer Details

Endpoint:

```http
GET /legacy-bank/api/customers/{customerId}
```

Description:

Return full customer profile and linked accounts.

Example response:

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

Legacy review points:

- Large response DTOs
- Sensitive field exposure
- Missing account ownership validation
- Null handling issues
- Broad exception handling

## API 3: Check Balance

Endpoint:

```http
GET /legacy-bank/api/accounts/{accountNumber}/balance
```

Description:

Return the balance for an account.

Example response:

```json
{
  "status": "SUCCESS",
  "accountNumber": "10000001",
  "availableBalance": 50000.00,
  "currency": "INR",
  "lastUpdated": "2026-06-14 10:30:00"
}
```

Legacy review points:

- Monetary type selection
- Missing authentication
- Account status handling
- Old date formatting
- Inconsistent error responses

## API 4: Transfer Money

Endpoint:

```http
POST /legacy-bank/api/transfers
```

Example request:

```json
{
  "fromAccount": "10000001",
  "toAccount": "10000002",
  "amount": 2500.00,
  "remarks": "Rent payment"
}
```

Example response:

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
- Transfer amount must be greater than zero
- Source account must have sufficient balance
- Transaction history must be created
- Source account balance must decrease
- Destination account balance must increase

Legacy review points:

- Manual transaction management
- Race conditions during balance update
- Missing idempotency key
- Weak amount validation
- Possible floating point money mistakes
- Partial update failure handling
- Repeated business validation

## Database Schema

### CUSTOMER

```sql
CUSTOMER_ID
FIRST_NAME
LAST_NAME
EMAIL
PHONE
ADDRESS
STATUS
CREATED_DATE
```

### ACCOUNT

```sql
ACCOUNT_NUMBER
CUSTOMER_ID
ACCOUNT_TYPE
BALANCE
CURRENCY
STATUS
LAST_UPDATED
```

### TRANSACTION_HISTORY

```sql
TRANSACTION_ID
FROM_ACCOUNT
TO_ACCOUNT
AMOUNT
CURRENCY
REMARKS
STATUS
CREATED_DATE
```

## Dummy Data

Seed the database with:

- 5 active customers
- 1 inactive customer
- 8 bank accounts
- 1 low-balance account
- 1 inactive account
- Multiple transaction history records

The data should support both successful and failing API scenarios.

## Intentional Legacy Code Characteristics

The code should intentionally include realistic old-code patterns:

- XML-heavy configuration
- WAR deployment model
- Long controller methods
- Long service methods
- Mutable JavaBeans
- Manual DTO mapping
- Manual input validation
- JDBC SQL inside DAO classes
- Utility classes with static methods
- Checked exceptions
- Broad `try/catch` blocks
- Old `java.util.Date` and `java.sql.Timestamp`
- Inconsistent naming conventions
- Inconsistent response handling
- Minimal test coverage

The application should still run correctly. The goal is reviewable legacy code, not completely broken code.

## Implementation Phases

### Phase 1: Project Skeleton

- Create Maven WAR project
- Add Spring MVC legacy dependencies
- Add Servlet dependency
- Add HSQLDB dependency
- Add `web.xml`
- Add `dispatcher-servlet.xml`
- Add `applicationContext.xml`
- Configure datasource in XML

### Phase 2: Database Setup

- Create `schema.sql`
- Create `data.sql`
- Configure HSQLDB file database
- Add basic database initializer
- Load dummy customer, account, and transaction data

### Phase 3: Domain and DTO Classes

- Create model classes
- Create request DTOs
- Create response DTOs
- Create exception classes
- Create utility classes

### Phase 4: DAO Layer

- Implement customer search query
- Implement customer details query
- Implement account lookup query
- Implement balance lookup query
- Implement balance update query
- Implement transaction insert query

### Phase 5: Service Layer

- Implement customer search logic
- Implement customer details logic
- Implement balance check logic
- Implement transfer money logic
- Add intentionally verbose validation
- Add old-style exception handling

### Phase 6: Controller Layer

- Implement customer APIs
- Implement account balance API
- Implement transfer API
- Add manual request handling where suitable
- Add inconsistent error responses for review discussion

### Phase 7: Review Support

- Add README run instructions
- Add sample curl commands
- Add limited JUnit 4 tests
- Add known review checklist
- Document intentional legacy decisions

## Sample curl Commands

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

Use the finished application to review:

- SQL injection risks
- Money handling problems
- Transaction atomicity
- Concurrent transfer safety
- Missing authentication and authorization
- Customer/account ownership checks
- Sensitive data exposure
- Error response consistency
- Validation duplication
- Oversized service methods
- Business logic in controllers
- Exception handling quality
- Missing test coverage
- Maintainability of XML configuration
- First areas to modernize

## Final Deliverable

The final output should be a runnable dummy Java backend named `legacy-bank`.

It should include:

- Maven WAR project
- Legacy Spring MVC configuration
- HSQLDB embedded database
- Seed data
- APIs for customer search, customer details, balance check, and transfer
- Sample curl commands
- Basic tests
- Documentation explaining intentional legacy design choices

