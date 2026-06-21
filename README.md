# Medical Manager

<p align="center">
  <img src="frontend/static/img/logo.png" alt="Medical Manager logo" width="180">
</p>

Medical Manager is a full-stack web application designed to centralize the management and access to medical information. It provides separate interfaces for patients, healthcare professionals, and administrators, adapting the available features and information to the permissions and responsibilities of each role.

The application includes authentication and role-based access control, PDF generation, clinical document storage, automatic email notifications, database migrations, automated tests, and containerized deployment. It can be executed locally using Docker and PostgreSQL or deployed on AWS using EC2, RDS, and S3.

This project was developed as a Bachelor's Degree Final Project in Computer Engineering at Universidad Rey Juan Carlos.

## Features

### Patients

- View clinical history.
- Request and cancel appointments.
- View prescriptions, medical tests, reports, and vaccines.
- Download clinical documents and their medical history as PDF.
- Exchange messages with healthcare professionals.
- Receive in-app alerts and email reminders.
- Manage profile data.

### Healthcare professionals

- Search for and view patients.
- Manage appointments.
- Register prescriptions, tests, reports, and vaccines.
- Attach PDF documents to clinical records.
- Exchange messages with patients.
- Manage personal quick notes.
- View and download patient clinical histories.

### Administrators

- Create, edit, enable, disable, and delete user accounts.
- Search and filter registered users.
- View application metrics and activity charts.

## Technologies

### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Maven
- Mustache
- OpenHTMLToPDF

### Frontend

- Vue 3
- JavaScript
- Vite
- FullCalendar
- Chart.js

### Persistence and external services

- PostgreSQL
- Flyway
- Amazon RDS
- Amazon S3
- SMTP

### Testing and deployment

- JUnit
- Spring Boot Test
- REST Assured
- Selenium
- Vitest
- Docker
- Docker Compose
- GitHub Actions
- Amazon EC2

## Project structure

```text
medical_manager/
├── backend/
│   ├── docker/             # Dockerfile and Docker Compose files
│   └── src/
│       ├── main/           # Backend code and Flyway migrations
│       └── test/           # Backend tests
├── frontend/
│   ├── static/             # Vue components, JavaScript, CSS and images
│   ├── templates/          # HTML templates
│   └── tests/              # Frontend tests
├── scripts/                # Auxiliary scripts
└── .github/workflows/      # GitHub Actions workflows
```

## Requirements

The following tools are required to run the project locally:

- Java 21
- Node.js 22
- npm
- Docker and Docker Compose
- Git

Maven does not need to be installed separately because the repository includes Maven Wrapper.

## Local execution

### 1. Clone the repository

```bash
git clone https://github.com/aduranvilla/medical_manager.git
cd medical_manager
```

### 2. Install and build the frontend

```bash
cd frontend
npm ci
npm run build:frontend
cd ..
```

### 3. Start PostgreSQL

Start the development database using Docker Compose:

```bash
docker compose -f backend/docker/docker-compose-dev.yml up -d db
```

The default database configuration is:

| Property | Value |
|---|---|
| Port | `5433` |
| Database | `medical_manager_dev` |
| Username | `medical_manager_dev` |
| Password | `medical_manager_dev_password` |

### 4. Start the backend on Windows

Run the following commands in PowerShell:

```powershell
cd backend
$env:DB_HOST="localhost"
$env:DB_PORT="5433"
$env:DB_NAME="medical_manager_dev"
$env:DB_USERNAME="medical_manager_dev"
$env:DB_PASSWORD="medical_manager_dev_password"
.\mvnw.cmd spring-boot:run
```

### 5. Start the backend on Linux or macOS

```bash
cd backend
export DB_HOST=localhost
export DB_PORT=5433
export DB_NAME=medical_manager_dev
export DB_USERNAME=medical_manager_dev
export DB_PASSWORD=medical_manager_dev_password
./mvnw spring-boot:run
```

The application will be available at:

[http://localhost:8080/login](http://localhost:8080/login)

## Initial user

Flyway automatically creates an administrator account:

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin` |

This account can be used to create patient, healthcare professional, and administrator accounts.

The default credentials are intended only for local development and should be changed in other environments.

## Stopping the environment

Stop the backend by pressing `Ctrl+C`.

Stop PostgreSQL from the project root:

```bash
docker compose -f backend/docker/docker-compose-dev.yml down
```

To remove the volume and all local development data:

```bash
docker compose -f backend/docker/docker-compose-dev.yml down -v
```

## Tests

### Backend tests

From the `backend` directory:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

### Frontend tests

From the `frontend` directory:

```bash
npm run test:frontend
```

Unit and integration tests can also be executed separately:

```bash
npm run test:frontend:unit
npm run test:frontend:integration
```

Frontend integration tests require the backend to be running.

## Docker

The project includes several Docker Compose files:

| File | Purpose |
|---|---|
| `docker-compose.yml` | Complete local environment |
| `docker-compose-dev.yml` | Development environment |
| `docker-compose-test.yml` | Isolated test database |
| `docker-compose-rds.yml` | Deployment using Amazon RDS |

Build the application image with:

```bash
docker build -f backend/docker/Dockerfile -t medical-manager .
```

## Continuous integration and delivery

GitHub Actions is used to automate:

- Backend and frontend compilation.
- Unit tests.
- Integration tests.
- API and user interface tests.
- Docker image construction and publication.

Workflow results are available in the repository's [Actions](https://github.com/aduranvilla/medical_manager/actions) section.

## Optional services

### Email notifications

Email notifications require the following environment variable:

```text
MAIL_APP_PASSWORD
```

The application can run without this value, but email delivery will not be available.

### Amazon S3

Amazon S3 storage is disabled by default. The following variables are required to enable it:

```text
S3_STORAGE_ENABLED=true
S3_BUCKET=your_bucket_name
AWS_REGION=eu-south-2
```

Valid AWS credentials must also be available in the execution environment.

## Author

**Álvaro Durán Villa**

Bachelor's Degree Final Project in Computer Engineering developed at Universidad Rey Juan Carlos.
