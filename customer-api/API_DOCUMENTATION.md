# Customer Management API Documentation

## Base URL
`http://localhost:8081/api/customers`


---

## Endpoints

### 1. Get All Customers

- **URL:** `/api/customers`
- **Method:** `GET`
- **Query Params:**
    - `page` (optional): 
    - `size` (optional):
    - `sortBy` (optional): 
    - `sortDir` (optional): 

**Success Response (200 OK):**
```json
{
    "customers": [
        {
            "id": 1,
            "customerCode": "C001",
            "fullName": "John Doe",
            "email": "john.doe@example.com",
            "phone": "+1-555-0101",
            "address": "123 Main St, New York, NY 10001",
            "status": "ACTIVE",
            "createdAt": "2025-10-25T10:00:00"
        }
    ],
    "currentPage": 0,
    "totalItems": 1,
    "totalPages": 1
}