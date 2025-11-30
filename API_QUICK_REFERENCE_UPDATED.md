# 🎯 Updated API Quick Reference

## 🔄 What Changed?

| Change | Before | After |
|--------|--------|-------|
| **Category Field** | ✅ Included | ❌ Removed |
| **Archive Field** | ❌ Missing | ✅ Added |
| **Delete Endpoint** | `DELETE /api/medicaments/{id}` | ❌ Removed |
| **Archive Endpoints** | ❌ None | ✅ Added 3 endpoints |
| **Stock Visibility** | Public | 🔒 Pharmacist/Doctor Only |

---

## 📊 All 12 Endpoints

### 🟢 PUBLIC (4 endpoints - No Auth)
```
GET /api/medicaments                    → List all active medications
GET /api/medicaments/{id}               → Get specific medication  
GET /api/medicaments/search?name=...    → Search medications
GET /api/medicaments/inventory/count    → Count total medications
```

### 🔒 PHARMACIST/DOCTOR (3 endpoints - Auth Required)
```
GET /api/medicaments/low-stock/{num}    → Find medications with low stock
GET /api/medicaments/category/{keyword} → Search by category keyword
GET /api/medicaments/archived/list      → View archived medications
```

### 👷 PHARMACIST ONLY (5 endpoints - Auth Required)
```
POST /api/medicaments                   → Create medication
PUT /api/medicaments/{id}               → Update medication details
PUT /api/medicaments/{id}/quantity      → Update stock quantity
PUT /api/medicaments/{id}/archive       → Archive medication (soft delete)
PUT /api/medicaments/{id}/restore       → Restore archived medication
```

---

## 📝 Request/Response Examples

### Create Medication (NEW - No Category!)
```bash
POST /api/medicaments
Authorization: Basic pharmacien@hospital.com:Pharmacien@1234

{
  "name": "Aspirin 100mg",
  "quantity": 500,
  "description": "Pain relief",
  "price": 1.50
}

Response: 201 Created
{
  "message": "Medicament created successfully",
  "type": "success",
  "data": {
    "id": "507f...",
    "name": "Aspirin 100mg",
    "quantity": 500,
    "description": "Pain relief",
    "price": 1.50,
    "archived": false,
    "createdAt": "2024-11-28T...",
    "updatedAt": "2024-11-28T..."
  }
}
```

### Update Stock Quantity
```bash
PUT /api/medicaments/{id}/quantity
Authorization: Basic pharmacien@hospital.com:Pharmacien@1234

{
  "quantity": 350
}

Response: 200 OK
{
  "message": "Quantity updated successfully",
  "type": "success",
  "data": {
    "id": "{id}",
    "quantity": 350,
    "archived": false,
    ...
  }
}
```

### Archive Medication (Soft Delete)
```bash
PUT /api/medicaments/{id}/archive
Authorization: Basic pharmacien@hospital.com:Pharmacien@1234

Response: 200 OK
{
  "message": "Medicament archived successfully",
  "type": "success",
  "data": {
    "id": "{id}",
    "name": "Aspirin 100mg",
    "archived": true,
    ...
  }
}
```

### Restore Archived Medication
```bash
PUT /api/medicaments/{id}/restore
Authorization: Basic pharmacien@hospital.com:Pharmacien@1234

Response: 200 OK
{
  "message": "Medicament restored successfully",
  "type": "success",
  "data": {
    "id": "{id}",
    "name": "Aspirin 100mg",
    "archived": false,
    ...
  }
}
```

### Get Archived Medications
```bash
GET /api/medicaments/archived/list
Authorization: Basic pharmacien@hospital.com:Pharmacien@1234

Response: 200 OK
{
  "message": "Archived medicaments retrieved successfully",
  "type": "success",
  "count": 3,
  "data": [
    { "id": "...", "name": "...", "archived": true, ... }
  ]
}
```

### Get Low Stock Alerts
```bash
GET /api/medicaments/low-stock/100
Authorization: Basic pharmacien@hospital.com:Pharmacien@1234

Response: 200 OK
{
  "message": "Low stock medicaments retrieved successfully",
  "type": "success",
  "threshold": 100,
  "count": 4,
  "data": [
    { medications with quantity <= 100 }
  ]
}
```

---

## 🧪 Test Workflow (Updated)

### Step-by-Step:
```
1. GET /api/medicaments                 (Public - List all)
2. GET /api/medicaments/{id}            (Public - Get one)
3. GET /api/medicaments/search          (Public - Search)
4. POST /api/medicaments                (Pharmacist - Create)
5. PUT /api/medicaments/{id}/quantity   (Pharmacist - Update stock)
6. PUT /api/medicaments/{id}/archive    (Pharmacist - Archive)
7. PUT /api/medicaments/{id}/restore    (Pharmacist - Restore)
8. GET /api/medicaments/archived/list   (Pharmacist/Doctor - View archived)
```

---

## 🔑 Authentication

```
Username: pharmacien@hospital.com
Password: Pharmacien@1234
Type: HTTP Basic Auth
```

Base URL: `http://localhost:8081`

---

## ❌ What Was Removed

1. **Category Field**
   - No longer part of medication model
   - Category searches use keyword matching instead

2. **DELETE Endpoint**
   - `DELETE /api/medicaments/{id}` removed
   - Use `PUT /api/medicaments/{id}/archive` instead

3. **Hard Delete**
   - Medications are now soft-deleted (archived)
   - Data preserved for audit trails

---

## ✅ What Was Added

1. **Archived Field**
   - Boolean flag (default: `false`)
   - All new medications start as active
   - Can be toggled via archive/restore endpoints

2. **Archive Endpoints**
   - Archive: `PUT /api/medicaments/{id}/archive`
   - Restore: `PUT /api/medicaments/{id}/restore`
   - List: `GET /api/medicaments/archived/list`

3. **Access Control**
   - Low-stock: PHARMACIST/DOCTOR only
   - Category: PHARMACIST/DOCTOR only
   - Archived list: PHARMACIST/DOCTOR only

---

## 📦 Postman Collection

**File**: `Medicament_API_Updated_Collection.postman_collection.json`

**Contains**:
- ✅ 4 PUBLIC endpoints
- ✅ 3 PHARMACIST/DOCTOR endpoints
- ✅ 5 PHARMACIST endpoints
- ✅ 6 ERROR TEST cases
- ✅ 8-step COMPLETE WORKFLOW

---

## 💡 Key Points

### About Category
- Removed as a dedicated field
- Search by keywords using generic category search
- Reduces schema complexity

### About Archive
- **NOT a delete** - medication data preserved
- **Soft delete** - can be restored anytime
- **Audit-friendly** - track medication history

### About Quantity
- Quick update without touching other fields
- Use case: Receiving stock, dispensing medications
- Endpoint: `PUT /api/medicaments/{id}/quantity`

### About Roles
- **Doctor** can view stock levels (read-only)
- **Pharmacist** can manage everything
- **Public** users can only search/list

---

## 🚀 Ready to Test?

1. Import `Medicament_API_Updated_Collection.postman_collection.json`
2. Choose a test from one of 4 folders
3. Click "Send"
4. See results immediately!

All endpoints ready at: `http://localhost:8081`

---

**Status**: ✅ PRODUCTION READY - All changes implemented and compiled successfully!
