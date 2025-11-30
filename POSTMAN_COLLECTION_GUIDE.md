# 🧪 Postman Collection Guide - Medicament API

## 📥 How to Import the Collection

### Step 1: Open Postman
- Launch Postman application
- If you don't have it, download from: https://www.postman.com/downloads/

### Step 2: Import Collection
**Method 1 - Using Import Button:**
1. Click **Import** button (top left)
2. Select **Upload Files**
3. Browse to: `Medicament_API_Collection.postman_collection.json`
4. Click **Import**

**Method 2 - Drag & Drop:**
1. Open Postman
2. Drag the `.json` file directly into Postman

**Method 3 - Copy/Paste:**
1. Open the `.json` file in a text editor
2. Copy all content
3. In Postman → **Import** → **Raw Text** tab
4. Paste and click **Import**

---

## 🔧 Setting Up Environment Variables

After importing, configure these variables in Postman:

### Create Environment
1. Click **Environments** (left sidebar)
2. Click **Create Environment**
3. Name it: `Medicament_API_Local`
4. Add variables:

| Variable | Value |
|----------|-------|
| `base_url` | `http://localhost:8081` |
| `medicament_id` | (auto-populated) |
| `new_medicament_id` | (auto-populated) |

---

## 📊 Collection Overview

### 5 Main Folders

#### 1️⃣ **PUBLIC - Read Only** (6 endpoints)
✅ No authentication required

- **Get All Medications** - List all items
- **Get Medication by ID** - Fetch single item
- **Search by Name** - Find medications
- **Filter by Category** - Category filtering
- **Get Low Stock** - Stock alerts
- **Get Count** - Total inventory count

#### 2️⃣ **PHARMACIST - Create/Update/Delete** (4 endpoints)
🔒 Requires ROLE_PHARMACIST authentication

- **Create New Medication** - POST new item
- **Update Medication (Full)** - PUT all fields
- **Update Quantity Only** - Quick quantity update
- **Delete Medication** - Remove item

#### 3️⃣ **ERROR TESTING** (5 endpoints)
Testing error scenarios and validation

- **Missing Authentication** - 401 test
- **Invalid Credentials** - 401 test
- **Missing Required Field** - 400 test
- **Invalid Quantity** - 400 test
- **Medication Not Found** - 404 test

#### 4️⃣ **COMPLETE WORKFLOW TEST** (8 steps)
Full CRUD cycle demonstration

- Step 1: Get all medications
- Step 2: Get specific medication
- Step 3: Search medications
- Step 4: Create new medication
- Step 5: Verify creation
- Step 6: Update medication
- Step 7: Delete medication
- Step 8: Verify deletion

---

## ✅ Authentication Setup

The collection includes pre-configured authentication for all protected endpoints.

### Test Credentials (Already in Collection)
```
Username: pharmacien@hospital.com
Password: Pharmacien@1234
Type: Basic Auth
```

✅ **All pharmacist endpoints already have authentication configured!**

---

## 🚀 Running Tests

### Individual Request
1. Click any request in the collection
2. Review the details
3. Click **Send**
4. Check response in bottom panel

### Run Full Collection
1. Hover over **Medicament Management API** (main folder)
2. Click **Run** icon (play button)
3. This opens the Collection Runner
4. Select which requests to run
5. Click **Run Collection**

### Run Specific Folder
1. Hover over folder name (e.g., "PUBLIC - Read Only")
2. Click **Run** icon
3. Select requests to run
4. Click **Run Folder**

---

## 📝 Request Details

### PUBLIC Endpoints (No Auth Needed)

#### 1. Get All Medications
```
GET /api/medicaments
```
✅ Returns: List of 8 test medications

#### 2. Get by ID
```
GET /api/medicaments/{{medicament_id}}
```
💡 **Tip**: Run "Get All Medications" first to auto-populate `medicament_id`

#### 3. Search by Name
```
GET /api/medicaments/search?name=paracetamol
```
Try these search terms:
- `paracetamol` (150 units)
- `amoxicillin` (80 units)
- `met` (partial match)
- `ib` (Ibuprofen partial)

#### 4. Filter by Category
```
GET /api/medicaments/category/Antibiotics
```
Available categories:
- Antibiotics
- Painkillers
- Cardiovascular
- Endocrine
- Gastrointestinal

#### 5. Low Stock Alert
```
GET /api/medicaments/low-stock/100
```
Shows medications with quantity ≤ 100
Try different thresholds: 50, 100, 150, 200

#### 6. Inventory Count
```
GET /api/medicaments/inventory/count
```
Returns total count: 8 (or more if you added items)

---

### PHARMACIST Endpoints (Auth Required)

#### 1. Create Medication ✨
```
POST /api/medicaments
```

**Default Request Body:**
```json
{
  "name": "Aspirin 100mg",
  "quantity": 500,
  "description": "Blood thinner and pain reliever",
  "category": "Painkillers",
  "price": 1.50
}
```

**Try creating these:**
```json
{
  "name": "Vitamin D3 1000IU",
  "quantity": 1000,
  "description": "Vitamin D supplement",
  "category": "Supplements",
  "price": 0.50
}
```

#### 2. Update Medication (All Fields)
```
PUT /api/medicaments/{{medicament_id}}
```

**Can update any combination:**
```json
{
  "name": "Aspirin 500mg",
  "quantity": 450,
  "description": "Stronger dose",
  "category": "Painkillers",
  "price": 2.00
}
```

#### 3. Update Quantity Only
```
PUT /api/medicaments/{{medicament_id}}/quantity
```

**Simple body:**
```json
{
  "quantity": 350
}
```

Perfect for quick stock updates!

#### 4. Delete Medication
```
DELETE /api/medicaments/{{medicament_id}}
```

⚠️ **This is permanent!**

---

## 🧪 Test Examples & Tips

### Example 1: Test Complete Workflow
1. Open **COMPLETE WORKFLOW TEST** folder
2. Run requests in order (1 → 8)
3. The workflow will:
   - Create a test medication
   - Update its quantity
   - Delete it
   - Verify deletion

### Example 2: Test All Public Endpoints
1. Open **PUBLIC - Read Only** folder
2. Run the collection (all 6 requests)
3. All should return 200 OK

### Example 3: Test Error Handling
1. Open **ERROR TESTING** folder
2. Run each request
3. Verify expected error codes:
   - 401 (no auth)
   - 400 (bad request)
   - 404 (not found)

### Example 4: Search Different Items
1. Open **Search by Name** request
2. Change `name` parameter:
   - `paracetamol` → Find painkillers
   - `antibiotic` → Find antibiotics
   - `atorv` → Partial match
3. Send and check results

---

## 📊 Understanding Responses

### Success Response (200/201)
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
      "price": 2.5,
      "createdAt": "2024-11-28T10:30:00",
      "updatedAt": "2024-11-28T10:30:00"
    }
  ]
}
```

### Error Response (400/401/404)
```json
{
  "message": "Medicament name is required",
  "type": "error"
}
```

---

## 🔐 Authentication Troubleshooting

### If you get 401 Unauthorized:

1. **Check credentials in request:**
   - Go to request → **Auth** tab
   - Should show: Username: `pharmacien@hospital.com`
   - Should show: Password: `Pharmacien@1234`

2. **Verify database user:**
   - Check backend logs during startup
   - Should show: `✓ pharmacien user created`

3. **Try manually:**
   - Edit credentials
   - Save
   - Try again

### If auth works on one request but not another:
- Check if endpoint is in **PHARMACIST folder**
- GET requests don't need auth (PUBLIC folder)
- POST/PUT/DELETE need auth

---

## 💾 Saving Responses

### Save Response to Variable
```
In test script, responses are automatically saved to:
- pm.environment.set("medicament_id", jsonData.data.id)
- pm.environment.set("new_medicament_id", jsonData.data.id)

These are used in {{medicament_id}} placeholders
```

### Export Collection
1. Right-click collection name
2. Click **Export**
3. Choose location
4. Click **Export**

---

## 🎯 Quick Reference - Common Tasks

### Task: List all medications
→ Click **Get All Medications** → Send

### Task: Find medication by name
→ Click **Search by Name** → Change name parameter → Send

### Task: Add new medication
→ Click **Create New Medication** → Edit JSON → Send

### Task: Update stock quantity
→ Click **Update Quantity Only** → Change quantity → Send

### Task: Delete medication
→ Click **Delete Medication** → Send

### Task: Test complete cycle
→ Run **COMPLETE WORKFLOW TEST** folder

---

## 📞 Common Issues

### Issue: "Cannot connect to server"
**Solution**: Ensure backend is running
```bash
mvnw.cmd spring-boot:run
```

### Issue: "401 Unauthorized"
**Solution**: Check credentials or endpoint auth requirements

### Issue: "400 Bad Request"
**Solution**: Check JSON syntax and required fields

### Issue: "404 Not Found"
**Solution**: Verify medication ID exists

### Issue: Variables not working {{medicament_id}}
**Solution**: 
1. Run "Get All Medications" first
2. Check response contains ID
3. Check variable is set in environment

---

## ✨ Advanced Features

### Pre-request Scripts
```javascript
// Automatically sets base_url
if (!pm.environment.get('base_url')) {
    pm.environment.set('base_url', 'http://localhost:8081');
}
```

### Test Scripts
Each request includes validation tests:
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});
```

### Auto-set Variables
After creating medication, ID is automatically saved:
```javascript
var jsonData = pm.response.json();
pm.environment.set("new_medicament_id", jsonData.data.id);
```

---

## 🎓 Learning Path

1. **Start Here**: Run "Get All Medications"
2. **Explore**: Run each PUBLIC endpoint
3. **Create**: Run "Create New Medication"
4. **Update**: Run "Update Quantity Only"
5. **Delete**: Run "Delete Medication"
6. **Verify**: Run full "COMPLETE WORKFLOW TEST"
7. **Test Errors**: Try ERROR TESTING endpoints

---

## 📚 Additional Resources

- **API Docs**: `MEDICAMENT_API_DOCUMENTATION.md`
- **Testing Guide**: `QUICK_API_TESTING_GUIDE.md`
- **Architecture**: `ARCHITECTURE_DIAGRAMS.md`

---

## ✅ Verification Checklist

Before using in production:

- [ ] Import collection successfully
- [ ] All 6 PUBLIC endpoints return 200 OK
- [ ] All 4 PHARMACIST endpoints return 201 OK (with auth)
- [ ] Error tests return expected status codes
- [ ] Complete workflow runs without errors
- [ ] Variables auto-populate correctly
- [ ] Authentication works

---

**Happy Testing! 🚀**

If you encounter issues, check the troubleshooting section or refer to the main API documentation.
