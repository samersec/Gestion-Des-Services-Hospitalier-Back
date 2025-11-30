# Quick API Testing Guide

## 🧪 Test the Medicament API Endpoints

### Setup
- Backend URL: `http://localhost:8081`
- MongoDB must be running
- Application must be started: `mvnw.cmd spring-boot:run`

---

## 📌 Test Credentials
```
Email:    pharmacien@hospital.com
Password: Pharmacien@1234

Base64 Encoded: cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0
```

---

## 🔓 Public Read Endpoints (No Authentication Required)

### 1. Get All Medications
```bash
curl -X GET http://localhost:8081/api/medicaments
```

**Expected Response**:
```json
{
  "message": "Medicaments retrieved successfully",
  "type": "success",
  "count": 8,
  "data": [
    {
      "id": "...",
      "name": "Paracetamol 500mg",
      "quantity": 150,
      "description": "Antipyretic and analgesic",
      "category": "Painkillers",
      "price": 2.5,
      "createdAt": "2024-11-28T...",
      "updatedAt": "2024-11-28T..."
    }
  ]
}
```

---

### 2. Get Single Medication by ID
```bash
# Replace {id} with actual MongoDB ObjectId from GET all response
curl -X GET http://localhost:8081/api/medicaments/{id}
```

**Example**:
```bash
curl -X GET http://localhost:8081/api/medicaments/507f1f77bcf86cd799439011
```

---

### 3. Search Medications by Name
```bash
curl -X GET "http://localhost:8081/api/medicaments/search?name=paracetamol"
```

**Try these searches**:
- `?name=amoxicillin` - Antibiotics
- `?name=ibuprofen` - Painkillers
- `?name=met` - Partial match (Metformin)

---

### 4. Filter by Category
```bash
curl -X GET http://localhost:8081/api/medicaments/category/Antibiotics
```

**Available categories**:
- `Antibiotics`
- `Painkillers`
- `Cardiovascular`
- `Endocrine`
- `Gastrointestinal`

---

### 5. Get Low Stock Items
```bash
# Get medications with quantity <= 100
curl -X GET http://localhost:8081/api/medicaments/low-stock/100
```

**Try different thresholds**:
- `?threshold=50` - Very low stock
- `?threshold=200` - All items

---

### 6. Get Inventory Count
```bash
curl -X GET http://localhost:8081/api/medicaments/inventory/count
```

**Expected Response**:
```json
{
  "message": "Medicament count retrieved successfully",
  "type": "success",
  "total": 8
}
```

---

## 🔒 Pharmacist-Only Endpoints (Authentication Required)

### 7. Create New Medication
```bash
curl -X POST http://localhost:8081/api/medicaments \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Aspirin 100mg",
    "quantity": 500,
    "description": "Blood thinner and pain reliever",
    "category": "Painkillers",
    "price": 1.50
  }'
```

**Required Fields**: `name`, `quantity`  
**Optional Fields**: `description`, `category`, `price`

**Expected Response (201 Created)**:
```json
{
  "message": "Medicament created successfully",
  "type": "success",
  "data": {
    "id": "...",
    "name": "Aspirin 100mg",
    "quantity": 500,
    "description": "Blood thinner and pain reliever",
    "category": "Painkillers",
    "price": 1.50,
    "createdAt": "2024-11-28T...",
    "updatedAt": "2024-11-28T..."
  }
}
```

**Test with invalid data**:
```bash
# Missing name (should fail)
curl -X POST http://localhost:8081/api/medicaments \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{"quantity": 500}'
```

---

### 8. Update Medication (All Fields)
```bash
# Replace {id} with actual medication ID
curl -X PUT http://localhost:8081/api/medicaments/{id} \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Aspirin 500mg",
    "quantity": 450,
    "description": "Updated stronger dose",
    "category": "Painkillers",
    "price": 2.00
  }'
```

**Note**: All fields are optional; only update the fields you need

---

### 9. Update Quantity Only (Quick Update)
```bash
curl -X PUT http://localhost:8081/api/medicaments/{id}/quantity \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{"quantity": 350}'
```

**Use case**: Restock without changing other fields

---

### 10. Delete Medication
```bash
curl -X DELETE http://localhost:8081/api/medicaments/{id} \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0"
```

**Expected Response**:
```json
{
  "message": "Medicament deleted successfully",
  "type": "success",
  "deletedId": "..."
}
```

---

## 🧪 Test Workflow

### Complete CRUD Test Sequence

1. **Create a test medication**:
```bash
curl -X POST http://localhost:8081/api/medicaments \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{"name":"TestMed123","quantity":100,"description":"Test medication","category":"Testing","price":5.0}'
```

2. **Save the returned ID** from response

3. **Get the medication**:
```bash
curl -X GET http://localhost:8081/api/medicaments/{saved_id}
```

4. **Search for it**:
```bash
curl -X GET "http://localhost:8081/api/medicaments/search?name=TestMed"
```

5. **Update the medication**:
```bash
curl -X PUT http://localhost:8081/api/medicaments/{saved_id} \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{"quantity":50}'
```

6. **Update just the quantity**:
```bash
curl -X PUT http://localhost:8081/api/medicaments/{saved_id}/quantity \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{"quantity":25}'
```

7. **Delete the medication**:
```bash
curl -X DELETE http://localhost:8081/api/medicaments/{saved_id} \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0"
```

8. **Verify deletion**:
```bash
curl -X GET http://localhost:8081/api/medicaments/{saved_id}
```
Should return 404 Not Found

---

## 🔑 Authentication Tests

### Valid Authentication
```bash
curl -X POST http://localhost:8081/api/medicaments \
  -H "Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0" \
  -H "Content-Type: application/json" \
  -d '{"name":"AuthTest","quantity":100}'
```
Should return **201 Created**

### Invalid/Missing Authentication
```bash
curl -X POST http://localhost:8081/api/medicaments \
  -H "Content-Type: application/json" \
  -d '{"name":"AuthTest","quantity":100}'
```
Should return **401 Unauthorized**

### Wrong Credentials
```bash
curl -X POST http://localhost:8081/api/medicaments \
  -H "Authorization: Basic aW52YWxpZEBlbWFpbDppbnZhbGlk" \
  -H "Content-Type: application/json" \
  -d '{"name":"AuthTest","quantity":100}'
```
Should return **401 Unauthorized**

---

## 🛠️ Using Postman

### Import as Raw Text

1. Open Postman
2. Create new Request
3. Copy any curl command above
4. Paste into address bar (Postman will parse it)
5. Click Send

### Manual Setup in Postman

**Request**: POST `/api/medicaments`

**URL**: `http://localhost:8081/api/medicaments`

**Headers**:
```
Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0
Content-Type: application/json
```

**Body** (raw JSON):
```json
{
  "name": "Aspirin 100mg",
  "quantity": 500,
  "description": "Blood thinner",
  "category": "Painkillers",
  "price": 1.50
}
```

---

## 📊 Expected Database State

### After Seeding (on startup)
```
8 medications in inventory:
- Paracetamol 500mg: 150 units
- Ibuprofen 200mg: 200 units
- Amoxicillin 500mg: 80 units
- Lisinopril 10mg: 120 units
- Metformin 500mg: 200 units
- Omeprazole 20mg: 100 units
- Atorvastatin 20mg: 90 units
- Doxycycline 100mg: 50 units
```

### After Test Workflow
```
7 original medications + 1 test medication created
Then test medication deleted
Result: Back to 8 original medications
```

---

## 🐛 Troubleshooting

### 401 Unauthorized
- ❌ Check Base64 encoding is correct
- ✅ Use: `cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkAxMjM0`
- ✅ Or encode yourself: `echo -n "pharmacien@hospital.com:Pharmacien@1234" | base64`

### 404 Not Found
- ❌ Wrong medication ID
- ✅ Copy ID directly from GET all response
- ✅ Verify ID exists before updating/deleting

### 400 Bad Request
- ❌ Missing required fields
- ✅ Always include `name` and `quantity` for POST
- ✅ Check JSON syntax is valid

### Connection Refused
- ❌ Backend not running
- ✅ Start with: `mvnw.cmd spring-boot:run`
- ✅ Wait for "Started ServerApplication"

### No Data/Empty Response
- ❌ Database not seeded
- ✅ Check application startup logs
- ✅ Restart application to re-seed

---

## 💡 Tips

- Use `-i` flag to see HTTP headers: `curl -i -X GET http://localhost:8081/api/medicaments`
- Use `jq` for pretty JSON output: `curl ... | jq`
- Save responses to file: `curl ... > response.json`
- Use `-v` for verbose output: `curl -v -X GET http://localhost:8081/api/medicaments`

---

**Last Updated**: November 28, 2024
