#!/usr/bin/env powershell
# Script to create a doctor account via API

param(
    [string]$Email = "doctor@example.com",
    [string]$FirstName = "John",
    [string]$LastName = "Doe",
    [string]$Password = "Test1234",
    [string]$Phone = "+33612345678",
    [string]$BirthDate = "1980-05-15",
    [string]$BloodType = "O+"
)

$body = @{
    nom = $LastName
    prenom = $FirstName
    email = $Email
    password = $Password
    telephone = $Phone
    dateNaissance = $BirthDate
    groupeSanguin = $BloodType
} | ConvertTo-Json

Write-Host "Creating doctor account..."
Write-Host "Email: $Email"
Write-Host "Name: $FirstName $LastName"
Write-Host ""

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/api/users/create-doctor" `
      -Method POST `
      -Headers @{"Content-Type"="application/json"} `
      -Body $body `
      -ErrorAction Stop

    $data = $response.Content | ConvertFrom-Json
    
    if ($data.type -eq "success") {
        Write-Host "✓ Doctor account created successfully!" -ForegroundColor Green
        Write-Host "Email: $Email"
        Write-Host "Password: $Password"
    } else {
        Write-Host "✗ Error: $($data.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "✗ Failed to create doctor account" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)"
    Write-Host ""
    Write-Host "Make sure the backend server is running at http://localhost:8081"
}
