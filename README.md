# AgriNexus

Full-stack agricultural marketplace connecting farmers and buyers through crop
residue trading.

## Project structure

- `SmartKisanMitra-Frontend/` - HTML, CSS, and JavaScript frontend
- `KisanValue-Backend/` - Spring Boot REST API

## Requirements

- Java 21
- Maven
- MySQL
- VS Code Live Server (or another static web server)

## Run the backend

Create the database:

```sql
CREATE DATABASE khushal_db;
```

In PowerShell, set the connection settings (use your own MySQL password):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/khushal_db"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your MySQL password>"
cd .\KisanValue-Backend
mvn spring-boot:run
```

The API starts at `http://localhost:8081/api`.

## Run the frontend

Open `SmartKisanMitra-Frontend/index.html` with VS Code Live Server. The
frontend calls the backend at `http://localhost:8081/api`.

See the frontend and backend READMEs for API details and project limitations.
