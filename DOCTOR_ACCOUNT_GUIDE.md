# Guide: Create Doctor Account

## Option 1: Automatic Test Doctor (EASIEST)

When you start your server, it will automatically create a test doctor account with these credentials:

```
Email: doctor@test.com
Password: Test1234
Role: medecin
```

**Steps:**
1. Start your backend server: `mvn spring-boot:run`
2. The test doctor account will be created automatically
3. Go to the Doctor Login page
4. Login with: `doctor@test.com` / `Test1234`

✅ **Advantage**: No manual setup needed, automatic on first run!

---

## Option 2: Create Doctor via API

If you want to create additional doctor accounts programmatically:

### Using curl (PowerShell):
```powershell
$body = @{
    nom = "Dupont"
    prenom = "Jean"
    email = "doctor2@test.com"
    password = "Test1234"
    telephone = "+33612345678"
    dateNaissance = "1980-05-15"
    groupeSanguin = "O+"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8081/api/users/create-doctor" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

### Using Postman:
1. Method: `POST`
2. URL: `http://localhost:8081/api/users/create-doctor`
3. Body (JSON):
```json
{
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "doctor2@test.com",
    "password": "Test1234",
    "telephone": "+33612345678",
    "dateNaissance": "1980-05-15",
    "groupeSanguin": "O+"
}
```

Response:
```json
{
    "message": "Compte médecin créé avec succès",
    "type": "success",
    "doctor": {...}
}
```

---

## Option 3: MongoDB Compass (Manual)

If you prefer to create accounts manually in MongoDB:

1. Open MongoDB Compass
2. Connect to: `mongodb://localhost:27017/DeWini`
3. Go to `User` collection
4. Insert Document (click Insert Document button)
5. Paste this JSON (replace PASSWORD with a bcrypt hash):

```json
{
  "_id": {"$oid": "..."},
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "doctor@test.com",
  "password": "$2a$12$...", // Need bcrypt hash - use Option 1 or 2 instead!
  "role": "medecin",
  "telephone": "+33612345678",
  "dateNaissance": "1980-05-15",
  "groupeSanguin": "O+"
}
```

⚠️ **Note**: The password must be bcrypt-hashed. Use Option 1 or 2 instead!

---

## Files Created/Modified

✅ **New file**: `DataSeeder.java` - Automatically creates test doctor on startup
✅ **Modified**: `UserController.java` - Added `/api/users/create-doctor` endpoint

---

## Summary

1. **Recommended**: Start the server and use the automatic test doctor account (Option 1)
2. **For production**: Use the API endpoint (Option 2) with proper authentication
3. **Manual**: MongoDB Compass for direct database manipulation (Option 3)

Your test doctor account will be ready immediately on first server startup! 🎉
