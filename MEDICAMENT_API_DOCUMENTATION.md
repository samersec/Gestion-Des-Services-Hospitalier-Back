# Medicament API Documentation

## Overview
Complete REST API for pharmaceutical medication management with full CRUD operations, search functionality, and role-based access control. Only users with `ROLE_PHARMACIST` can create, update, or delete medications.

---

## Entity Structure

### Medicament Model
```json
{
  "id": "ObjectId (MongoDB)",
  "name": "string - Medication name",
  "quantity": "integer - Available stock quantity",
  "description": "string - Medication description and details",
  "category": "string - Drug category (e.g., Antibiotics, Painkillers)",
  "price": "decimal - Unit price in EUR",
  "createdAt": "LocalDateTime - Timestamp of creation",
  "updatedAt": "LocalDateTime - Last update timestamp"
}
```

---

## API Endpoints

### 1. GET /api/medicaments
**Retrieve all medicaments in the inventory**

- **Method**: GET
- **Authentication**: Not required (public access)
- **Parameters**: None
- **Response**: 
```json
{
  "message": "Medicaments retrieved successfully",
  "type": "success",
  "count": 8,
  "data": [
    {
      "id": "507f1f77bcf86cd799439011",
      "name": "Paracetamol 500mg",
      "quantity": 150,
      "description": "Antipyretic and analgesic",
      "category": "Painkillers",
      "price": 2.50,
      "createdAt": "2024-11-28T10:30:00",
      "updatedAt": "2024-11-28T10:30:00"
    }
  ]
}
```

---

### 2. GET /api/medicaments/{id}
**Retrieve a specific medicament by ID**

- **Method**: GET
- **Authentication**: Not required
- **Parameters**: 
  - `id` (path): MongoDB ObjectId of the medicament
- **Response**:
```json
{
  "message": "Medicament retrieved successfully",
  "type": "success",
  "data": { /* medicament object */ }
}
```
- **Error Response** (404):
```json
{
  "message": "Medicament not found with ID: 507f1f77bcf86cd799439011",
  "type": "error"
}
```

---

### 3. GET /api/medicaments/search?name=...
**Search medicaments by name (case-insensitive, partial match)**

- **Method**: GET
- **Authentication**: Not required
- **Parameters**:
  - `name` (query): Search term (e.g., "paracetamol")
- **Example**: `GET /api/medicaments/search?name=amoxicillin`
- **Response**:
```json
{
  "message": "Search completed successfully",
  "type": "success",
  "searchQuery": "amoxicillin",
  "count": 1,
  "data": [ /* matching medicaments */ ]
}
```

---

### 4. GET /api/medicaments/category/{category}
**Retrieve medicaments filtered by category**

- **Method**: GET
- **Authentication**: Not required
- **Parameters**:
  - `category` (path): Category name (e.g., "Antibiotics")
- **Example**: `GET /api/medicaments/category/Cardiovascular`
- **Response**:
```json
{
  "message": "Medicaments retrieved successfully",
  "type": "success",
  "category": "Cardiovascular",
  "count": 2,
  "data": [ /* medicaments in category */ ]
}
```

---

### 5. GET /api/medicaments/low-stock/{threshold}
**Retrieve medicaments with low stock (quantity ≤ threshold)**

- **Method**: GET
- **Authentication**: Not required
- **Parameters**:
  - `threshold` (path): Maximum quantity for low stock alert (e.g., 100)
- **Example**: `GET /api/medicaments/low-stock/100`
- **Response**:
```json
{
  "message": "Low stock medicaments retrieved successfully",
  "type": "success",
  "threshold": 100,
  "count": 3,
  "data": [ /* low stock medicaments */ ]
}
```

---

### 6. GET /api/medicaments/inventory/count
**Get total count of medicaments in inventory**

- **Method**: GET
- **Authentication**: Not required
- **Parameters**: None
- **Response**:
```json
{
  "message": "Medicament count retrieved successfully",
  "type": "success",
  "total": 8
}
```

---

### 7. POST /api/medicaments
**Create a new medicament**

- **Method**: POST
- **Authentication**: Required - `ROLE_PHARMACIST`
- **Authorization**: Only pharmacists can create medications
- **Request Body**:
```json
{
  "name": "Aspirin 100mg",
  "quantity": 500,
  "description": "Blood thinner and pain reliever",
  "category": "Painkillers",
  "price": 1.50
}
```
- **Required Fields**: `name`, `quantity`
- **Optional Fields**: `description`, `category`, `price`
- **Validation**:
  - `name` must not be empty
  - `quantity` must be >= 0
- **Success Response** (201 Created):
```json
{
  "message": "Medicament created successfully",
  "type": "success",
  "data": {
    "id": "507f1f77bcf86cd799439012",
    "name": "Aspirin 100mg",
    "quantity": 500,
    "description": "Blood thinner and pain reliever",
    "category": "Painkillers",
    "price": 1.50,
    "createdAt": "2024-11-28T11:45:30",
    "updatedAt": "2024-11-28T11:45:30"
  }
}
```
- **Error Response** (400):
```json
{
  "message": "Medicament name is required",
  "type": "error"
}
```

---

### 8. PUT /api/medicaments/{id}
**Update an existing medicament**

- **Method**: PUT
- **Authentication**: Required - `ROLE_PHARMACIST`
- **Authorization**: Only pharmacists can modify medications
- **Parameters**:
  - `id` (path): MongoDB ObjectId of the medicament
- **Request Body** (all fields optional):
```json
{
  "name": "Aspirin 500mg",
  "quantity": 450,
  "description": "Updated description",
  "category": "Painkillers",
  "price": 2.00
}
```
- **Success Response**:
```json
{
  "message": "Medicament updated successfully",
  "type": "success",
  "data": { /* updated medicament object */ }
}
```
- **Error Response** (404):
```json
{
  "message": "Medicament not found with ID: 507f1f77bcf86cd799439012",
  "type": "error"
}
```

---

### 9. PUT /api/medicaments/{id}/quantity
**Update only the quantity of a medicament (quick stock update)**

- **Method**: PUT
- **Authentication**: Required - `ROLE_PHARMACIST`
- **Authorization**: Only pharmacists can modify quantities
- **Parameters**:
  - `id` (path): MongoDB ObjectId of the medicament
- **Request Body**:
```json
{
  "quantity": 350
}
```
- **Validation**:
  - `quantity` must be >= 0
- **Success Response**:
```json
{
  "message": "Quantity updated successfully",
  "type": "success",
  "data": { /* updated medicament with new quantity */ }
}
```

---

### 10. DELETE /api/medicaments/{id}
**Delete a medicament from inventory**

- **Method**: DELETE
- **Authentication**: Required - `ROLE_PHARMACIST`
- **Authorization**: Only pharmacists can delete medications
- **Parameters**:
  - `id` (path): MongoDB ObjectId of the medicament
- **Success Response**:
```json
{
  "message": "Medicament deleted successfully",
  "type": "success",
  "deletedId": "507f1f77bcf86cd799439012"
}
```
- **Error Response** (404):
```json
{
  "message": "Medicament not found with ID: 507f1f77bcf86cd799439012",
  "type": "error"
}
```

---

## Authentication & Authorization

### Required Credentials
All write operations (POST, PUT, DELETE) require HTTP Basic Authentication with a user account having `ROLE_PHARMACIST`.

### Example Using cURL
```bash
# Create medicament with authentication
curl -X POST http://localhost:8081/api/medicaments \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic [base64_encoded_credentials]" \
  -d '{
    "name": "Aspirin 100mg",
    "quantity": 500,
    "description": "Blood thinner",
    "category": "Painkillers",
    "price": 1.50
  }'

# Base64 encoding example (for pharmacien@hospital.com:Pharmacien@1234):
# echo -n "pharmacien@hospital.com:Pharmacien@1234" | base64
# cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0
```

### Test Credentials
```
Email: pharmacien@hospital.com
Password: Pharmacien@1234
Role: pharmacien
```

---

## Default Test Data

### Pre-seeded Medicaments
The DataSeeder automatically creates 8 test medications on application startup:

1. **Paracetamol 500mg** - 150 units - €2.50 - Painkillers
2. **Ibuprofen 200mg** - 200 units - €3.00 - Painkillers
3. **Amoxicillin 500mg** - 80 units - €5.50 - Antibiotics
4. **Lisinopril 10mg** - 120 units - €4.25 - Cardiovascular
5. **Metformin 500mg** - 200 units - €2.75 - Endocrine
6. **Omeprazole 20mg** - 100 units - €3.50 - Gastrointestinal
7. **Atorvastatin 20mg** - 90 units - €6.00 - Cardiovascular
8. **Doxycycline 100mg** - 50 units - €4.75 - Antibiotics

---

## HTTP Status Codes

| Code | Meaning | Scenario |
|------|---------|----------|
| 200 | OK | Successful GET or PUT request |
| 201 | Created | Successful POST request |
| 400 | Bad Request | Invalid input or missing required fields |
| 401 | Unauthorized | Missing or invalid authentication |
| 403 | Forbidden | User lacks ROLE_PHARMACIST permission |
| 404 | Not Found | Resource not found in database |
| 500 | Internal Server Error | Server-side error |

---

## Response Format

All responses follow a consistent JSON format:

### Success Response
```json
{
  "message": "Descriptive success message",
  "type": "success",
  "data": { /* response data */ }
}
```

### Error Response
```json
{
  "message": "Descriptive error message",
  "type": "error"
}
```

---

## Implementation Notes

### Technology Stack
- **Framework**: Spring Boot 3.5.0
- **Database**: MongoDB
- **Authentication**: Spring Security with HTTP Basic Auth
- **Language**: Java 17

### Key Features
✅ Full CRUD operations  
✅ Case-insensitive search functionality  
✅ Role-based access control (ROLE_PHARMACIST)  
✅ Category filtering  
✅ Low stock alerts  
✅ Inventory counting  
✅ Automatic timestamp tracking (createdAt, updatedAt)  
✅ Comprehensive error handling  
✅ Detailed logging for debugging  
✅ CORS enabled for frontend integration  

### Database Collection
- **Collection Name**: `medicaments`
- **Index on**: `name` (for efficient search)

### Logging
All operations are logged with:
- INFO level for standard operations
- WARN level for missing resources
- ERROR level for exceptions

Access logs in application console for debugging.

---

## Integration Examples

### Frontend (JavaScript/TypeScript)
```typescript
// Create medicament
const createMed = async (medData: Medicament) => {
  const response = await fetch('http://localhost:8081/api/medicaments', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': 'Basic ' + btoa('pharmacien@hospital.com:Pharmacien@1234')
    },
    body: JSON.stringify(medData)
  });
  return response.json();
};

// Get all medicaments
const getMedicaments = async () => {
  const response = await fetch('http://localhost:8081/api/medicaments');
  return response.json();
};

// Search medicaments
const searchMedicaments = async (query: string) => {
  const response = await fetch(`http://localhost:8081/api/medicaments/search?name=${query}`);
  return response.json();
};
```

---

## File Locations

| File | Path |
|------|------|
| Entity | `src/main/java/com/example/server/model/Medicament.java` |
| Repository | `src/main/java/com/example/server/repository/MedicamentRepository.java` |
| Service | `src/main/java/com/example/server/service/MedicamentService.java` |
| Controller | `src/main/java/com/example/server/controllers/MedicamentController.java` |
| DataSeeder | `src/main/java/com/example/server/config/DataSeeder.java` |
| Security Config | `src/main/java/com/example/server/config/SecurityConfig.java` |

---

## Support & Debugging

### Common Issues

**Issue**: 403 Forbidden when creating medicament
- **Solution**: Ensure user has `ROLE_PHARMACIST` role in database

**Issue**: 404 Not Found when searching
- **Solution**: Verify medicament exists; check search query syntax

**Issue**: CORS errors in frontend
- **Solution**: Allowed origins are configured for `localhost:5173` and `localhost:5174`

### Logs Location
Application logs output to console. Check startup logs for seeded medicament data confirmation.

---

Generated: November 28, 2024
Version: 1.0.0
