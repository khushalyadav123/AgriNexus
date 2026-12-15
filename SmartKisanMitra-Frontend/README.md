# Smart Kisan Mitra Frontend

Frontend matching the supplied Smart Kisan Mitra dashboard design.

## Run
You can simply open `index.html` in VS Code with Live Server.

Recommended VS Code extension:
Live Server

## Backend
The frontend calls the Spring Boot backend at `http://localhost:8081/api`.
The connected Crop Residue Marketplace uses:
- `GET /api/categories`
- `GET /api/residues?page=0&size=12`
- `POST /api/residues`

Start the Spring Boot backend first:
```powershell
cd ..\KisanValue-Backend
mvn spring-boot:run
```

Then open this project's `index.html` using VS Code Live Server. This repository
has an extra `SmartKisanMitra-Frontend` folder inside the workspace, so if Live
Server opens the workspace root, open
`http://127.0.0.1:5501/SmartKisanMitra-Frontend/` (or use the port shown by
Live Server). Backend CORS allows the common Live Server ports 5500 and 5501;
restart Spring Boot after changing its CORS configuration.

Use the farmer registration form to create a farmer account. The backend stores
the password as a BCrypt hash and does not include it in user API responses; the
returned farmer ID is filled into the residue listing form automatically.

The profit calculator runs locally in the browser. Crop recommendations, mandi
rates, weather, AI assistant, disease detection, and farm-profile APIs are not
implemented by the current backend yet; the UI indicates this rather than
pretending those requests succeeded.

Disease upload UI is included as a frontend-only placeholder.
