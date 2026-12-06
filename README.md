# Santé Digital (`sante-digital`)

Backend REST API for a digital healthcare information system (**Système d'Information de Santé Digital**), built with **Spring Boot** and **Java 21**. It manages patients, doctors, consultations, prescriptions, laboratory analyses, and pharmacy dispensations with **Keycloak (OAuth2 / JWT)** role-based access control.

## Tech Stack

- **Java**: 21
- **Framework**: Spring Boot 3.4.5 (Spring Web, Spring Data JPA, Spring Validation, Spring Security)
- **Authentication & Authorization**: OAuth2 Resource Server (JWT via Keycloak)
- **Database**: Microsoft SQL Server (`mssql-jdbc`)
- **Build Tool**: Maven (with included Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Utilities**: Lombok
- **Frontend**: React + TypeScript + Vite + Tailwind CSS (`frontend/`)

## Project Structure

```text
src/main/java/com/sante/santedigital/
├── SanteDigitalApplication.java
├── consultation/        # Medical consultations
├── laboratoire/         # Lab analysis requests & results
├── medecin/             # Doctors management
├── ordonnance/          # Prescriptions & status lifecycle
├── patient/             # Patients management
├── pharmacie/           # Pharmacies & medication dispensations
└── shared/
    ├── config/          # SecurityConfig (JWT & RBAC)
    └── exception/       # GlobalExceptionHandler
```

## Security & Roles

The API is stateless and secured as an OAuth2 Resource Server using Keycloak JWT tokens (`realm_access.roles` mapped to `ROLE_<ROLE>`):

| Role | Access Scope |
| --- | --- |
| `PATIENT` | Patient endpoints (`/api/patients/**`) |
| `MEDECIN` | Patients, Doctors, Consultations, Prescriptions, Lab endpoints |
| `LABORATOIRE` | Laboratory endpoints (`/api/laboratoire/**`) |
| `PHARMACIE` | Prescriptions (`/api/ordonnances/**`) and Pharmacy endpoints (`/api/pharmacie/**`) |

## API Endpoints

### Patients (`/api/patients`)
- `GET /api/patients` — List all patients
- `GET /api/patients/{id}` — Get patient by ID
- `GET /api/patients/nin/{nin}` — Get patient by NIN
- `POST /api/patients` — Create a patient
- `PUT /api/patients/{id}` — Update a patient
- `DELETE /api/patients/{id}` — Delete a patient

### Médecins (`/api/medecins`)
- `GET /api/medecins` — List all doctors
- `GET /api/medecins/{id}` — Get doctor by ID
- `GET /api/medecins/numOrdre/{numOrdre}` — Get doctor by order number
- `POST /api/medecins` — Create a doctor
- `PUT /api/medecins/{id}` — Update a doctor
- `DELETE /api/medecins/{id}` — Delete a doctor

### Consultations (`/api/consultations`)
- `GET /api/consultations` — List all consultations
- `GET /api/consultations/{id}` — Get consultation by ID
- `GET /api/consultations/patient/{patientId}` — Get consultations by patient
- `GET /api/consultations/medecin/{medecinId}` — Get consultations by doctor
- `POST /api/consultations` — Create a consultation
- `PUT /api/consultations/{id}` — Update a consultation
- `DELETE /api/consultations/{id}` — Delete a consultation

### Ordonnances (`/api/ordonnances`)
- `GET /api/ordonnances` — List all prescriptions
- `GET /api/ordonnances/{id}` — Get prescription by ID
- `GET /api/ordonnances/patient/{patientId}` — Get prescriptions by patient
- `GET /api/ordonnances/statut/{statut}` — Get prescriptions by status
- `POST /api/ordonnances` — Create a prescription
- `PUT /api/ordonnances/{id}/close` — Close a prescription
- `PUT /api/ordonnances/{id}/expire` — Mark a prescription as expired
- `DELETE /api/ordonnances/{id}` — Delete a prescription

### Laboratoire (`/api/laboratoire`)
- **Demandes d'analyse** (`/api/laboratoire/demandes`):
  - `GET /`, `GET /{id}`, `GET /patient/{patientId}`, `GET /statut/{statut}`, `POST /`, `PUT /{id}/statut`, `DELETE /{id}`
- **Résultats d'analyse** (`/api/laboratoire/resultats`):
  - `GET /`, `GET /{id}`, `GET /demande/{demandeId}`, `GET /alerte/{alerteCritique}`, `POST /`, `DELETE /{id}`

### Pharmacie (`/api/pharmacie`)
- `GET /api/pharmacie`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`
- **Dispensations** (`/api/pharmacie/dispensations`):
  - `GET /dispensations`, `GET /dispensations/{id}`, `GET /dispensations/pharmacie/{pharmacieId}`, `GET /dispensations/ordonnance/{ordonnanceId}`, `POST /dispensations`, `DELETE /dispensations/{id}`

## Getting Started

### Prerequisites
- **JDK 21**
- **Microsoft SQL Server** running on `localhost:1433` with database `sante_db`
- **Keycloak** running on `http://localhost:8082` with realm `sisd`

### Configuration
Update `src/main/resources/application.properties` if your database or Keycloak settings differ:
- Server port: `8080`
- Datasource URL: `jdbc:sqlserver://localhost:1433;databaseName=sante_db;encrypt=true;trustServerCertificate=true`
- Keycloak Issuer URI: `http://localhost:8082/realms/sisd`

### Run the Application

On Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

On Linux/macOS:
```bash
./mvnw spring-boot:run
```
