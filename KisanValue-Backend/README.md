# KisanValue - Crop Residue Marketplace Backend

A Spring Boot REST API where farmers can list crop residue, by-products and reusable materials that they normally discard, and buyers can discover them through a marketplace.

## Tech Stack
- Java 21
- Spring Boot 3.5.6
- Spring Web
- Spring Data JPA / Hibernate
- MySQL
- Bean Validation
- Maven

## Current modules
- User model with FARMER / BUYER / ADMIN roles
- Crop residue listing
- Categories
- Marketplace listing
- Search
- Pagination
- Soil-and-season crop recommendations
- Farm profile persistence
- Weather forecast (Open-Meteo)
- Rule-based farming assistant
- Basic leaf-image color screening
- Indicative mandi-rate demo data

## Run

1. Create the database (currently `khushal_db`):
   `CREATE DATABASE khushal_db;`
2. Set the datasource settings in PowerShell:
   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/khushal_db"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "<your MySQL password>"
   ```
   `DB_URL` and `DB_USERNAME` have local defaults. Set `DB_PASSWORD` only in
   your shell; do not commit database credentials.
3. Run from this directory:
   `mvn spring-boot:run`

The frontend expects this API at `http://localhost:8081/api`. Port 8080 may be used by another local application; CORS allows VS Code Live Server on ports 5500 and 5501.

## Frontend APIs

- `GET /api/categories`
- `GET /api/residues?page=0&size=12`
- `POST /api/residues`
- `POST /api/users`
- `GET /api/crop-advisor/recommendations?soilType=Loamy&season=Rabi`
- `GET /api/weather?location=Kanpur`
- `GET /api/mandi/rates?crop=Wheat&state=Uttar%20Pradesh&district=Kanpur`
- `POST /api/assistant/chat` with `{"question":"..."}`
- `POST /api/disease-detection/analyze` as multipart form data with an `image` file
- `GET /api/farms/{profileId}`
- `PUT /api/farms/{profileId}` with `{"areaAcres":5,"soilType":"Loamy","village":"Kanpur","state":"Uttar Pradesh"}`

Weather forecasts are fetched from Open-Meteo and require backend internet access. Mandi rates are clearly marked indicative demo values, not live APMC data. The assistant uses rule-based farming guidance, not a generative AI model. Leaf uploads receive basic color screening only; this is not a confirmed disease diagnosis.

## First API examples

POST `/api/categories`
```json
{
  "name": "Crop Residue",
  "description": "Agricultural residue and by-products"
}
```

POST `/api/residues`
```json
{
  "materialName": "Wheat Straw",
  "quantity": 500,
  "unit": "KG",
  "pricePerUnit": 6,
  "location": "Jhansi",
  "description": "Dry wheat straw suitable for cattle feed",
  "categoryId": 1,
  "farmerId": 1
}
```

GET `/api/residues?page=0&size=10`

GET `/api/residues/search?materialName=wheat&page=0&size=10`

## Next development steps
Authentication/JWT -> buyer orders -> earning calculation -> admin -> Swagger -> deployment.
