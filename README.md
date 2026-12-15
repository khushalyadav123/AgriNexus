# AgriNexus 🌱

### Smart Agricultural Marketplace & Farmer Assistance Platform

AgriNexus is a full-stack agricultural platform designed to connect farmers and buyers through crop residue trading. It enables farmers to list agricultural by-products and helps buyers discover reusable agricultural materials through a digital marketplace.

The platform also provides farming assistance features, including crop recommendations, weather information, farm profiles, and a rule-based farming assistant.

## Project Overview

AgriNexus consists of two integrated applications:

- **Frontend:** Interactive farmer dashboard built using HTML, CSS, and JavaScript.
- **Backend:** RESTful API developed using Java and Spring Boot.
- **Database:** MySQL for persistent data storage.

## Technology Stack

| Component | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 3.5.6 |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Frontend | HTML5, CSS3, JavaScript |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |
| External API | Open-Meteo Weather API |
| Development Tools | VS Code, Postman, Git, GitHub |

## Main Features

### 1. Crop Residue Marketplace
- Farmers can list agricultural residues and by-products.
- Buyers can discover available agricultural materials.
- Category-based marketplace.
- Search and pagination support.
- Listing information stored in MySQL.

### 2. Farmer Management
- Farmer registration.
- BCrypt password hashing.
- Farmer and buyer role models.
- Farm profile persistence.

### 3. Farming Assistance
- Soil and season-based crop recommendations.
- Weather forecast integration using Open-Meteo.
- Rule-based farming assistant.
- Basic leaf-image color screening.
- Indicative mandi-rate demonstration data.

### 4. Backend REST APIs
- RESTful endpoint development.
- Request validation.
- Database integration using Spring Data JPA.
- Structured API responses.

## Project Architecture

```text
                    AgriNexus
                        |
             +----------+----------+
             |                     |
          Frontend               Backend
             |                     |
        HTML / CSS / JS       Spring Boot
             |                     |
          Fetch API          REST Controllers
             |                     |
             |                  Services
             |                     |
             |                Repositories
             |                     |
             +---------------------+
                        |
                      MySQL
                        |
                Persistent Storage
```

## Repository Structure

```text
AgriNexus/
│
├── SmartKisanMitra-Frontend/
│   ├── index.html
│   ├── css/
│   ├── js/
│   └── README.md
│
├── KisanValue-Backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── pom.xml
│   └── README.md
│
├── .gitignore
└── README.md
```

## Prerequisites

Install the following before running the project:

- Java Development Kit (JDK) 21
- Apache Maven
- MySQL 8+
- Visual Studio Code
- VS Code Live Server extension (recommended)

## Getting Started

### Step 1: Clone the Repository

```bash
git clone https://github.com/khushalyadav123/AgriNexus.git
cd AgriNexus
```

### Step 2: Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE khushal_db;
```

### Step 3: Configure Database Connection

Open the backend configuration file:

`KisanValue-Backend/src/main/resources/application.properties`

Check the existing MySQL datasource configuration and update the database URL, username, and password according to your local MySQL setup.

Use your own local database credentials. Do not publish actual passwords or sensitive configuration values on GitHub.

**Important:** Keep private credentials out of committed files. Use environment variables or a local configuration file if your backend is configured to support them.

### Step 4: Start the Backend

Open PowerShell in the repository root:

```powershell
cd .\KisanValue-Backend
mvn spring-boot:run
```

Backend API base URL:

```text
http://localhost:8081/api
```

### Step 5: Start the Frontend

1. Open the `SmartKisanMitra-Frontend` folder in VS Code.
2. Open `index.html`.
3. Run it using the Live Server extension.

The frontend communicates with the Spring Boot backend at:

```text
http://localhost:8081/api
```

Make sure the backend is running before using the application.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | Get marketplace categories |
| GET | `/api/residues` | Get crop residue listings |
| POST | `/api/residues` | Create residue listing |
| POST | `/api/users` | Register farmer |
| GET | `/api/crop-advisor/recommendations` | Get crop recommendations |
| GET | `/api/weather` | Get weather forecast |
| GET | `/api/mandi/rates` | Get indicative mandi rates |
| POST | `/api/assistant/chat` | Get rule-based farming assistance |
| POST | `/api/disease-detection/analyze` | Basic leaf-image screening |
| GET | `/api/farms/{profileId}` | Get farm profile |
| PUT | `/api/farms/{profileId}` | Update farm profile |

## Important Notes & Limitations

- Weather forecasts require backend internet access.
- Mandi rates are indicative demonstration data, not verified live APMC rates.
- The farming assistant uses rule-based guidance, not a generative AI model.
- Leaf-image analysis performs basic color screening and is not a confirmed plant disease diagnosis.
- Some frontend modules may not yet be fully integrated with backend APIs.
- Production deployment requires additional security hardening.

## Future Enhancements

- JWT-based authentication and authorization.
- Buyer order management.
- Farmer earnings calculation.
- Admin dashboard and management.
- Swagger / OpenAPI documentation.
- Cloud deployment and production configuration.
- Improved crop disease analysis.

## Developer

**Khushal Yadav**

B.Tech – Computer Science / Information Technology  
SR Group of Institutions, Jhansi, Uttar Pradesh

GitHub: [khushalyadav123](https://github.com/khushalyadav123)

---

*AgriNexus — Connecting Farmers, Empowering Agriculture.*
