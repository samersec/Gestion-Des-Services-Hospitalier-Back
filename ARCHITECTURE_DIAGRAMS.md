# Architecture & Flow Diagrams

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Frontend (React/TypeScript)             │
│                    (localhost:5173/5174)                    │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP/REST
                       ▼
┌─────────────────────────────────────────────────────────────┐
│              MedicamentController (REST Layer)              │
│                  @RestController /api/medicaments           │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ GET /medicaments → getAllMedicaments()              │   │
│  │ GET /medicaments/{id} → getMedicamentById()         │   │
│  │ GET /search → searchMedicaments()                   │   │
│  │ GET /category/{cat} → getMedicamentsByCategory()    │   │
│  │ GET /low-stock/{thr} → getLowStockMedicaments()     │   │
│  │ GET /inventory/count → getMedicamentCount()         │   │
│  │ POST / → createMedicament() [PHARMACIST]            │   │
│  │ PUT /{id} → updateMedicament() [PHARMACIST]         │   │
│  │ PUT /{id}/quantity → updateQuantity() [PHARMACIST]  │   │
│  │ DELETE /{id} → deleteMedicament() [PHARMACIST]      │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────────────────┬──────────────────────────────────────┘
                       │ Service Layer
                       ▼
┌─────────────────────────────────────────────────────────────┐
│             MedicamentService (Business Logic)              │
│                    @Service                                 │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • getAllMedicaments()                                │   │
│  │ • getMedicamentById(id)                              │   │
│  │ • searchMedicamentByName(name)                       │   │
│  │ • getMedicamentsByCategory(category)                 │   │
│  │ • createMedicament(medicament)                       │   │
│  │ • updateMedicament(id, details)                      │   │
│  │ • deleteMedicament(id)                               │   │
│  │ • getLowStockMedicaments(threshold)                  │   │
│  │ • updateQuantity(id, quantity)                       │   │
│  │ • countMedicaments()                                 │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────────────────┬──────────────────────────────────────┘
                       │ Data Access
                       ▼
┌─────────────────────────────────────────────────────────────┐
│         MedicamentRepository (Data Access Layer)            │
│              extends MongoRepository                        │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ • save(medicament)                                   │   │
│  │ • findById(id)                                       │   │
│  │ • findAll()                                          │   │
│  │ • deleteById(id)                                     │   │
│  │ • findByNameIgnoreCaseContaining(name)               │   │
│  │ • findByCategory(category)                           │   │
│  │ • findByQuantityLessThanEqual(quantity)              │   │
│  │ • findAllByOrderByQuantityAsc()                       │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────────────────┬──────────────────────────────────────┘
                       │ MongoDB Driver
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                  MongoDB Database                           │
│         Collection: "medicaments"                           │
│    Database: "j2e" (mongodb://localhost:27017/j2e)          │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔄 Request/Response Flow - Create Medication

```
┌─────────────────────────────────────────────────────────────┐
│                    Frontend (React)                         │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ const addMedication = async (med) => {                │  │
│  │   const res = await fetch(                            │  │
│  │     'http://localhost:8081/api/medicaments',          │  │
│  │     {                                                  │  │
│  │       method: 'POST',                                 │  │
│  │       headers: {                                       │  │
│  │         'Content-Type': 'application/json',           │  │
│  │         'Authorization': 'Basic [base64]'             │  │
│  │       },                                               │  │
│  │       body: JSON.stringify(med)                        │  │
│  │     }                                                  │  │
│  │   );                                                   │  │
│  │ }                                                      │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ POST /api/medicaments
                       │ { "name": "...", "quantity": ... }
                       ▼
┌──────────────────────────────────────────────────────────────┐
│                    SecurityConfig                           │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ 1. Check Authentication                              │  │
│  │    - Validate Basic Auth credentials                 │  │
│  │    - Load user from database                         │  │
│  │ 2. Check Authorization                               │  │
│  │    - Verify hasRole("PHARMACIST")                    │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ ✓ Authenticated & Authorized
                       ▼
┌──────────────────────────────────────────────────────────────┐
│               MedicamentController                          │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ @PostMapping                                          │  │
│  │ public ResponseEntity<?> createMedicament(@Request.. │  │
│  │ {                                                     │  │
│  │   // 1. Validate input                               │  │
│  │   if (med.getName() == null) throw error;            │  │
│  │   if (med.getQuantity() < 0) throw error;            │  │
│  │                                                       │  │
│  │   // 2. Call service                                 │  │
│  │   Medicament created = service.createMedicament();   │  │
│  │                                                       │  │
│  │   // 3. Return response                              │  │
│  │   return ResponseEntity.status(201).body(response);  │  │
│  │ }                                                     │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────┐
│                 MedicamentService                           │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ public Medicament createMedicament(med)               │  │
│  │ {                                                     │  │
│  │   med.setCreatedAt(now);                              │  │
│  │   med.setUpdatedAt(now);                              │  │
│  │                                                       │  │
│  │   // Call repository to save                         │  │
│  │   return repository.save(med);                        │  │
│  │ }                                                     │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────┐
│              MedicamentRepository                           │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ public Medicament save(med)                           │  │
│  │ {                                                     │  │
│  │   // MongoDB driver generates ObjectId               │  │
│  │   // Inserts document into "medicaments" collection  │  │
│  │   return mongoTemplate.insert(med);                  │  │
│  │ }                                                     │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ MongoDB Insert Query
                       ▼
┌──────────────────────────────────────────────────────────────┐
│              MongoDB (Collection: medicaments)              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ {                                                     │  │
│  │   "_id": ObjectId("..."),                             │  │
│  │   "name": "Aspirin 100mg",                            │  │
│  │   "quantity": 500,                                    │  │
│  │   "description": "...",                               │  │
│  │   "category": "Painkillers",                          │  │
│  │   "price": 1.50,                                      │  │
│  │   "createdAt": ISODate("..."),                        │  │
│  │   "updatedAt": ISODate("...")                         │  │
│  │ }                                                     │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ Document created
                       ▼
┌──────────────────────────────────────────────────────────────┐
│         Return to MedicamentService                         │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ medicament.setId(newObjectId);  ← MongoDB sets ID    │  │
│  │ return medicament;                                   │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────┐
│       Return to MedicamentController                        │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ Map response:                                         │  │
│  │ {                                                     │  │
│  │   "message": "Medicament created successfully",       │  │
│  │   "type": "success",                                  │  │
│  │   "data": {medicament}                                │  │
│  │ }                                                     │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP 201 + JSON Body
                       ▼
┌──────────────────────────────────────────────────────────────┐
│                  Return to Frontend                         │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ Response:                                             │  │
│  │ {                                                     │  │
│  │   "message": "Medicament created successfully",       │  │
│  │   "type": "success",                                  │  │
│  │   "data": {                                           │  │
│  │     "id": "507f...",                                  │  │
│  │     "name": "Aspirin 100mg",                          │  │
│  │     "quantity": 500,                                  │  │
│  │     ...                                               │  │
│  │   }                                                   │  │
│  │ }                                                     │  │
│  │                                                       │  │
│  │ Frontend updates UI:                                  │  │
│  │ - Show success toast                                 │  │
│  │ - Add item to list                                   │  │
│  │ - Clear form                                         │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
```

---

## 🔑 Authentication Flow

```
┌─────────────────────────────────────────────────────────────┐
│                   Frontend                                  │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ User enters credentials:                              │  │
│  │ email: pharmacien@hospital.com                        │  │
│  │ password: Pharmacien@1234                             │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────┐
│           Base64 Encode Credentials                         │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ btoa("pharmacien@hospital.com:Pharmacien@1234")       │  │
│  │ = "cGhhcm1hY2llbkBob3NwaXRhbC5jb206UGhhcm1hY2llbkA"  │  │
│  │   "xMjM0"                                             │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────┐
│            Send POST with Authorization Header              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ POST /api/medicaments                                │  │
│  │ Authorization: Basic cGhhcm1hY2llbkBob3NwaXRhbC5j... │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP Request
                       ▼
┌──────────────────────────────────────────────────────────────┐
│              Spring Security Filter Chain                   │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ 1. BasicAuthenticationFilter                         │  │
│  │    - Extract Base64 from Authorization header       │  │
│  │    - Decode to email:password                        │  │
│  │                                                       │  │
│  │ 2. AuthenticationManager                             │  │
│  │    - Load user from database                         │  │
│  │    - Verify password with BCrypt encoder             │  │
│  │                                                       │  │
│  │ 3. SecurityContext                                   │  │
│  │    - Set authenticated user in context               │  │
│  │    - Store roles/authorities                         │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌──────────────────────────────────────────────────────────────┐
│           AuthorizationFilter                               │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ Check endpoint security rules:                        │  │
│  │                                                       │  │
│  │ POST /api/medicaments                                │  │
│  │ Requires: hasRole("PHARMACIST")                       │  │
│  │                                                       │  │
│  │ Check user roles:                                     │  │
│  │ User roles: ["ROLE_PHARMACIST"]                       │  │
│  │                                                       │  │
│  │ ✓ User has required role!                            │  │
│  │ ✓ Allow request to proceed                           │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────┬──────────────────────────────────────┘
                       │ ✓ Authorized
                       ▼
┌──────────────────────────────────────────────────────────────┐
│         MedicamentController                                │
│   (Process request as normal)                              │
└──────────────────────────────────────────────────────────────┘
```

---

## 📊 Data Model Diagram

```
┌─────────────────────────────────────────┐
│          Medicament Entity              │
├─────────────────────────────────────────┤
│ Fields:                                 │
├─────────────────────────────────────────┤
│ • id: String (ObjectId)                 │
│   └─ Auto-generated by MongoDB          │
│   └─ Unique identifier                  │
│                                         │
│ • name: String                          │
│   └─ Required                           │
│   └─ Example: "Paracetamol 500mg"       │
│                                         │
│ • quantity: Integer                     │
│   └─ Required                           │
│   └─ Example: 150                       │
│   └─ Constraint: >= 0                   │
│                                         │
│ • description: String                   │
│   └─ Optional                           │
│   └─ Example: "Antipyretic and..."      │
│                                         │
│ • category: String                      │
│   └─ Optional                           │
│   └─ Example: "Painkillers"             │
│   └─ Values: Antibiotics, Painkillers,  │
│       Cardiovascular, Endocrine, etc.   │
│                                         │
│ • price: Double                         │
│   └─ Optional                           │
│   └─ Example: 2.50 (EUR)                │
│                                         │
│ • createdAt: LocalDateTime              │
│   └─ Auto-generated on create           │
│   └─ ISO 8601 format                    │
│                                         │
│ • updatedAt: LocalDateTime              │
│   └─ Auto-generated on create/update    │
│   └─ ISO 8601 format                    │
└─────────────────────────────────────────┘
```

---

## 🔍 Query Flow Examples

### Example 1: Search by Name
```
Frontend Request:
  GET /api/medicaments/search?name=amoxicillin
        │
        ▼
MedicamentController.searchMedicaments("amoxicillin")
        │
        ▼
MedicamentService.searchMedicamentByName("amoxicillin")
        │
        ▼
MedicamentRepository.findByNameIgnoreCaseContaining("amoxicillin")
        │
        ▼
MongoDB Query:
  db.medicaments.find({ name: /amoxicillin/i })
        │
        ▼
Result: [{ id: "...", name: "Amoxicillin 500mg", ... }]
        │
        ▼
Frontend: Display search results
```

### Example 2: Low Stock Alert
```
Frontend Request:
  GET /api/medicaments/low-stock/100
        │
        ▼
MedicamentController.getLowStockMedicaments(100)
        │
        ▼
MedicamentService.getLowStockMedicaments(100)
        │
        ▼
MedicamentRepository.findByQuantityLessThanEqual(100)
        │
        ▼
MongoDB Query:
  db.medicaments.find({ quantity: { $lte: 100 } })
        │
        ▼
Result: [ 
  { name: "Amoxicillin 500mg", quantity: 80 },
  { name: "Atorvastatin 20mg", quantity: 90 },
  { name: "Doxycycline 100mg", quantity: 50 },
  { name: "Omeprazole 20mg", quantity: 100 }
]
        │
        ▼
Frontend: Show alert banner with low stock items
```

---

## 🔐 Role-Based Access Control Matrix

```
┌──────────────────────────────────────────────────────────────┐
│             Access Control Matrix                           │
├──────────────────────────────────────────────────────────────┤
│ Endpoint                    │ Public │ Pharmacist │ Required │
├─────────────────────────────┼────────┼────────────┼──────────┤
│ GET /medicaments            │   ✓    │     ✓      │  None    │
│ GET /medicaments/{id}       │   ✓    │     ✓      │  None    │
│ GET /medicaments/search     │   ✓    │     ✓      │  None    │
│ GET /medicaments/category   │   ✓    │     ✓      │  None    │
│ GET /medicaments/low-stock  │   ✓    │     ✓      │  None    │
│ GET /medicaments/count      │   ✓    │     ✓      │  None    │
├─────────────────────────────┼────────┼────────────┼──────────┤
│ POST /medicaments           │   ✗    │     ✓      │ PHARMACY │
│ PUT /medicaments/{id}       │   ✗    │     ✓      │ PHARMACY │
│ PUT /medicaments/quantity   │   ✗    │     ✓      │ PHARMACY │
│ DELETE /medicaments/{id}    │   ✗    │     ✓      │ PHARMACY │
└──────────────────────────────────────────────────────────────┘
```

---

## 📱 Database Operations Timeline

```
┌─────────────────────────────────────────────────────────────┐
│          Application Startup Sequence                       │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 1. Spring Boot starts                                       │
│    └─ Initialize Spring context                            │
│                                                             │
│ 2. DataSeeder initializes (implements CommandLineRunner)    │
│    └─ run() method executes automatically                   │
│                                                             │
│ 3. seedDefaultTestUsers()                                   │
│    └─ Check if admin@hospital.com exists                   │
│    └─ If not, create 4 default users                       │
│    └─ Output: "✓ Admin user created..."                    │
│                                                             │
│ 4. seedDefaultMedicaments()                                │
│    └─ For each of 8 medicines:                             │
│       ├─ Check if "Paracetamol 500mg" exists               │
│       ├─ If not, create with all fields                    │
│       └─ Output: "✓ Medicament created - Name: ... - Q.."  │
│                                                             │
│ 5. Application ready                                        │
│    └─ API endpoints available at http://localhost:8081     │
│                                                             │
│ Result: Database populated with:                           │
│   • 4 default users                                         │
│   • 8 test medications                                      │
│   • Ready for API testing                                  │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 🎯 Typical Usage Workflow

```
User Journey: Pharmacist Managing Inventory

┌─────────────────────────────────────────────────────────────┐
│ 1. Pharmacist logs in with credentials                      │
│    Email: pharmacien@hospital.com                           │
│    Password: Pharmacien@1234                                │
└────────────┬────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Frontend sends credentials (Base64 encoded)              │
│    HTTP Header: Authorization: Basic [base64]               │
└────────────┬────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Backend authenticates user                               │
│    ✓ Credentials verified                                   │
│    ✓ Role confirmed: ROLE_PHARMACIST                        │
└────────────┬────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Pharmacist views dashboard                               │
│    GET /api/medicaments → Display 8 items                   │
│    GET /api/medicaments/inventory/count → Show total: 8     │
│    GET /api/medicaments/low-stock/100 → Alert 4 items      │
└────────────┬────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Pharmacist receives shipment                             │
│    Updates inventory:                                       │
│    PUT /medicaments/abc123/quantity                         │
│    { "quantity": 200 }                                      │
└────────────┬────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────┐
│ 6. Pharmacist adds new medication                           │
│    POST /api/medicaments                                    │
│    { "name": "NewDrug", "quantity": 50, ... }               │
│    ✓ Created successfully                                   │
└────────────┬────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────┐
│ 7. Doctor searches for medication                           │
│    GET /api/medicaments/search?name=aspirin                │
│    ✓ Public read access (no auth needed)                    │
└─────────────────────────────────────────────────────────────┘
```

---

Generated: November 28, 2024
