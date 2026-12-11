# Event Management & Registration Platform

A full-stack web application that allows organizations to create and manage events and participants to explore events and register online.

## Technologies Used

### Frontend
- React.js
- JavaScript
- HTML
- CSS
- Vite

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT Authentication

### Database
- MySQL

### Tools
- Visual Studio Code
- Postman
- Git and GitHub

## Features

- Organization registration and login
- JWT-based authentication
- Create and manage events
- Publish events for public viewing
- Browse public events
- View event details
- Create and manage event tickets
- Participant registration
- View participant registrations
- Export registration details as CSV

## Project Structure

```text
Event-Management-Platform/
│
├── frontend/
│   ├── src/
│   └── package.json
│
├── backend/
│   ├── src/
│   └── pom.xml
│
├── .gitignore
└── README.md
```

## Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/Sachinmurali2005/Event-Management-Platform.git
```

### 2. Backend Setup

- Open the backend folder.
- Create a MySQL database named `event_management`.
- Configure your database username, password and JWT secret in `application.properties`.
- Install Java and Maven.
- Run the backend:

```bash
.\mvnw.cmd spring-boot:run
```

Backend runs at:

`http://localhost:8080`

### 3. Frontend Setup

- Open the frontend folder.
- Install dependencies:

```bash
npm install
```

- Start the development server:

```bash
npm run dev
```

Frontend runs at:

`http://localhost:5173`

## Authentication

The application uses JWT-based authentication to secure organization-related operations.

## Database

MySQL is used to store organization, event, ticket and participant registration details.

## Author

Sachin Murali

GitHub: https://github.com/Sachinmurali2005