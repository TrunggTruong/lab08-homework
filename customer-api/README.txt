# Customer API

## Student Information
- **Name:** Trương Lê Hiếu Trung
- **Student ID:** ITITWE21091   
- **Class:** Web Application Development_S1_2025-26_G01_lab02

## API Endpoints

### Base URL
`http://localhost:8081/api/customers`

### Endpoints Implemented
- ✅ GET /api/customers - Get all customers
- ✅ GET /api/customers/{id} - Get by ID
- ✅ POST /api/customers - Create customer
- ✅ PUT /api/customers/{id} - Update customer
- ✅ DELETE /api/customers/{id} - Delete customer
- ✅ GET /api/customers/search?keyword={keyword} - Search
- ✅ GET /api/customers/status/{status} - Filter by status
- ✅ Pagination and sorting
- ✅ PATCH for partial update
- [ ] Bonus features

## How to Run
1. Create database: `customer_management`
2. Update `application.properties` with your MySQL credentials
3. Run: `mvn spring-boot:run`
4. Test: Open Thunder Client or Postman
5. Import collection: `Customer_API.postman_collection.json`

## Testing
All endpoints tested with Thunder Client.
See `screenshots/` folder for test results.

## Features Implemented
- DTO pattern for request/response
- Validation with @Valid
- Exception handling with @RestControllerAdvice
- Custom exceptions (404, 409)
- Proper HTTP status codes
- Search and filter
- Pagination
- Sorting

## Known Issues
* **PATCH Null Handling:** The current PATCH implementation ignores `null` values, making it impossible to unset/delete a field (e.g., removing a phone number).
    * *Future Fix:* Implement `JsonNullable` wrapper pattern.
* **Search Performance:** Search uses `LIKE %keyword%` wildcards, which may cause full table scans on large datasets.
    * *Future Fix:* Integrate Full-Text Search indexing (e.g., Elasticsearch).
* **Concurrency Control:** The system lacks Optimistic Locking (`@Version`), posing a risk of "Lost Update" anomalies in high-concurrency scenarios.
    * *Future Fix:* Add JPA `@Version` field to entities.
* **Hardcoded Validation:** Regex patterns and validation rules are hardcoded in DTO annotations.
    * *Future Fix:* Externalize validation rules to database or configuration files.
* **No Rate Limiting:** The API currently has no request throttling, leaving it open to potential abuse.
    * *Future Fix:* Implement Rate Limiting using Redis or Bucket4j.

## Time Spent
Approximately 7 hours