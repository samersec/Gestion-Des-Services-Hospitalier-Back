# 🧪 Postman Quick Reference Card

## 📥 Import Steps

```
1. Download: Medicament_API_Collection.postman_collection.json
2. Postman → Import → Upload Files → Select file
3. Done! Ready to test
```

---

## 🔑 Authentication

```
Type: Basic Auth (Pre-configured in collection)

Username: pharmacien@hospital.com
Password: Pharmacien@1234
```

✅ All pharmacist endpoints already have this configured!

---

## 📋 All Endpoints Quick List

### 🟢 PUBLIC (No Auth - 6 Endpoints)

| # | Method | Endpoint | Purpose |
|---|--------|----------|---------|
| 1 | GET | `/api/medicaments` | List all medications |
| 2 | GET | `/api/medicaments/{id}` | Get single medication |
| 3 | GET | `/api/medicaments/search?name=...` | Search by name |
| 4 | GET | `/api/medicaments/category/{cat}` | Filter by category |
| 5 | GET | `/api/medicaments/low-stock/{thr}` | Low stock alert |
| 6 | GET | `/api/medicaments/inventory/count` | Total count |

**Example Searches:**
```
paracetamol  → Find "Paracetamol 500mg"
amoxicillin  → Find "Amoxicillin 500mg"
antibiotic   → Find all antibiotics
met          → Partial match "Metformin"
```

**Categories:**
```
Antibiotics, Painkillers, Cardiovascular, Endocrine, Gastrointestinal
```

---

### 🔒 PHARMACIST ONLY (Auth Required - 4 Endpoints)

| # | Method | Endpoint | Purpose |
|---|--------|----------|---------|
| 1 | POST | `/api/medicaments` | Create medication |
| 2 | PUT | `/api/medicaments/{id}` | Update all fields |
| 3 | PUT | `/api/medicaments/{id}/quantity` | Update quantity only |
| 4 | DELETE | `/api/medicaments/{id}` | Delete medication |

---

## 📊 Request/Response Examples

### Example 1: Get All Medications
```
Request:  GET /api/medicaments

Response: 200 OK
{
  "message": "Medicaments retrieved successfully",
  "type": "success",
  "count": 8,
  "data": [
    {
      "id": "507f...",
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

### Example 2: Search by Name
```
Request:  GET /api/medicaments/search?name=paracetamol

Response: 200 OK
{
  "message": "Search completed successfully",
  "type": "success",
  "searchQuery": "paracetamol",
  "count": 1,
  "data": [
    {
      "id": "507f...",
      "name": "Paracetamol 500mg",
      ...
    }
  ]
}
```

### Example 3: Create Medication
```
Request:  POST /api/medicaments
Auth:     Basic (pharmacien@hospital.com : Pharmacien@1234)
Body:
{
  "name": "Aspirin 100mg",
  "quantity": 500,
  "description": "Blood thinner",
  "category": "Painkillers",
  "price": 1.50
}

Response: 201 Created
{
  "message": "Medicament created successfully",
  "type": "success",
  "data": {
    "id": "NEW_ID_HERE",
    "name": "Aspirin 100mg",
    "quantity": 500,
    ...
  }
}
```

### Example 4: Update Quantity
```
Request:  PUT /api/medicaments/{id}/quantity
Auth:     Basic (pharmacien@hospital.com : Pharmacien@1234)
Body:
{
  "quantity": 350
}

Response: 200 OK
{
  "message": "Quantity updated successfully",
  "type": "success",
  "data": {
    "id": "{id}",
    "name": "...",
    "quantity": 350,
    ...
  }
}
```

### Example 5: Delete Medication
```
Request:  DELETE /api/medicaments/{id}
Auth:     Basic (pharmacien@hospital.com : Pharmacien@1234)

Response: 200 OK
{
  "message": "Medicament deleted successfully",
  "type": "success",
  "deletedId": "{id}"
}
```

---

## 🧪 Error Responses

### 400 Bad Request
```json
{
  "message": "Medicament name is required",
  "type": "error"
}
```

### 401 Unauthorized
```json
{
  "message": "Unauthorized",
  "type": "error"
}
```

### 404 Not Found
```json
{
  "message": "Medicament not found with ID: invalid-id",
  "type": "error"
}
```

---

## 🎯 Quick Testing Workflow

### Scenario 1: Browse Data
```
1. Get All Medications
   ↓
2. Get Medication by ID (use ID from #1)
   ↓
3. Search by Name (try: paracetamol)
   ↓
4. Filter by Category (try: Antibiotics)
```

### Scenario 2: Create & Update
```
1. Create New Medication
   ↓
2. Copy ID from response
   ↓
3. Update Quantity (paste ID)
   ↓
4. Get Medication by ID (verify update)
```

### Scenario 3: Complete Cycle
```
1. Create New Medication → saves ID
   ↓
2. Verify creation (get by ID)
   ↓
3. Update quantity
   ↓
4. Delete medication
   ↓
5. Verify deletion (should be 404)
```

---

## 💡 Pro Tips

### Tip 1: Auto-populate Variable
- Run "Get All Medications" first
- The ID is automatically saved to `{{medicament_id}}`
- Use it in next request: `Get Medication by ID`

### Tip 2: Search Different Terms
- Open "Search by Name"
- Change `name=paracetamol` to any medication
- Can use partial names: `name=par`, `name=am`, `name=met`

### Tip 3: Test Different Thresholds
- Open "Get Low Stock Medications"
- Change `100` to different values: `50`, `150`, `200`
- See different results based on quantity

### Tip 4: Try Different Categories
- Open "Filter by Category"
- Change path from `Antibiotics` to:
  - `Painkillers`
  - `Cardiovascular`
  - `Endocrine`
  - `Gastrointestinal`

### Tip 5: Test Error Cases
- Go to "ERROR TESTING" folder
- Run each request to see error handling
- Learn expected status codes

---

## 🚀 Running Collections

### Method 1: Individual Request
```
1. Click request name
2. Click "Send" button
3. See response at bottom
```

### Method 2: Run Folder
```
1. Hover over folder name
2. Click "Run" icon (play button)
3. Select which requests to run
4. Click "Run Folder"
```

### Method 3: Run All Tests
```
1. Click "Run" on main collection
2. Select "Complete Workflow Test" folder
3. Click "Run Collection"
4. Watch all 8 steps execute
```

---

## 🔧 Variables Used

```
Base URL:
  {{base_url}}
  Value: http://localhost:8081

Medication IDs:
  {{medicament_id}}        → First medication from list
  {{new_medicament_id}}    → Newly created medication
```

**These are auto-populated by collection scripts!**

---

## ✅ Test Data (Pre-seeded)

```
8 Medications available:

1. Paracetamol 500mg      (150 units) - Painkillers
2. Ibuprofen 200mg        (200 units) - Painkillers
3. Amoxicillin 500mg      (80 units)  - Antibiotics
4. Lisinopril 10mg        (120 units) - Cardiovascular
5. Metformin 500mg        (200 units) - Endocrine
6. Omeprazole 20mg        (100 units) - Gastrointestinal
7. Atorvastatin 20mg      (90 units)  - Cardiovascular
8. Doxycycline 100mg      (50 units)  - Antibiotics
```

---

## 🎓 Collection Structure

```
Medicament Management API
├── PUBLIC - Read Only (6 requests)
│   ├── Get All Medications
│   ├── Get Medication by ID
│   ├── Search by Name
│   ├── Filter by Category
│   ├── Get Low Stock
│   └── Get Inventory Count
│
├── PHARMACIST - Create/Update/Delete (4 requests)
│   ├── Create New Medication
│   ├── Update Medication (Full)
│   ├── Update Quantity Only
│   └── Delete Medication
│
├── ERROR TESTING (5 requests)
│   ├── Missing Authentication
│   ├── Invalid Credentials
│   ├── Missing Required Field
│   ├── Invalid Quantity
│   └── Medication Not Found
│
└── COMPLETE WORKFLOW TEST (8 steps)
    ├── Step 1: Get All
    ├── Step 2: Get Specific
    ├── Step 3: Search
    ├── Step 4: Create
    ├── Step 5: Verify Creation
    ├── Step 6: Update
    ├── Step 7: Delete
    └── Step 8: Verify Deletion
```

---

## 🆘 Troubleshooting

| Problem | Solution |
|---------|----------|
| Can't connect | Ensure backend is running: `mvnw.cmd spring-boot:run` |
| 401 Unauthorized | Check credentials: `pharmacien@hospital.com` : `Pharmacien@1234` |
| 400 Bad Request | Check JSON syntax and required fields |
| 404 Not Found | Verify medication ID exists |
| Variables empty | Run "Get All Medications" first |
| Import fails | Check JSON file isn't corrupted |

---

## 📞 Need Help?

1. **Check files**: `POSTMAN_COLLECTION_GUIDE.md` (detailed guide)
2. **See docs**: `MEDICAMENT_API_DOCUMENTATION.md`
3. **View tests**: `QUICK_API_TESTING_GUIDE.md`
4. **Check logs**: Backend console during requests

---

**Status**: ✅ Ready to Use

**All 15 endpoints** configured and ready for testing!

🚀 **Start testing now!**
