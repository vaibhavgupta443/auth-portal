# Auth Portal - Full Stack Authentication System

A production-ready authentication portal built with Quarkus, PostgreSQL, Node.js, and React.

## 🚀 Features

- ✅ User signup with BCrypt salted password encryption
- ✅ Email verification with expiring tokens
- ✅ JWT-based stateless authentication
- ✅ Conditional login messages based on email verification status
- ✅ Secure logout functionality
- ✅ Comprehensive testing (Backend: JUnit, Frontend: Jest)
- ✅ CORS protection and rate limiting

## 🛠️ Tech Stack

**Backend:**
- Quarkus (Java 17)
- PostgreSQL 18
- Maven 3.9+
- BCrypt for password hashing

**Middleware:**
- Node.js 18+
- Express.js
- JWT (jsonwebtoken)

**Frontend:**
- React 18
- Vite
- Axios
- React Router DOM

## 📋 Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+
- PostgreSQL 18+
- Git

## 🔧 Installation

### 1. Clone the Repository
```bash
git clone <your-repo-url>
cd auth-portal
```

### 2. Database Setup
```sql
CREATE DATABASE auth_portal;
```

### 3. Backend Setup
```bash
cd backend
# Update application.properties with your database credentials
mvn clean install
mvn quarkus:dev
```
Backend runs on: `http://localhost:8080`

### 4. Middleware Setup
```bash
cd node-middleware
npm install
# Create .env file (see .env.example)
node server.js
```
Middleware runs on: `http://localhost:3000`

### 5. Frontend Setup
```bash
cd frontend
npm install
npm run dev
```
Frontend runs on: `http://localhost:5173`

## 🧪 Running Tests

**Backend Tests:**
```bash
cd backend
mvn test
```

**Frontend Tests:**
```bash
cd frontend
npm test
```

## 📁 Project Structure

```
auth-portal/
├── backend/                 # Quarkus backend
│   ├── src/
│   │   ├── main/java/
│   │   │   └── com/authportal/
│   │   │       ├── controller/    # REST endpoints
│   │   │       ├── service/       # Business logic
│   │   │       ├── model/         # JPA entities
│   │   │       └── dto/           # Data transfer objects
│   │   └── test/                  # JUnit tests
│   └── pom.xml
├── node-middleware/         # Express middleware
│   ├── routes/              # API routes
│   ├── services/            # Email service
│   └── server.js
└── frontend/                # React frontend
    ├── src/
    │   ├── pages/           # Page components
    │   ├── services/        # API client
    │   └── __tests__/       # Jest tests
    └── package.json
```

## 🔐 Environment Variables

### Backend (`backend/src/main/resources/application.properties`)
```properties
quarkus.datasource.username=your_username
quarkus.datasource.password=your_password
```

### Middleware (`node-middleware/.env`)
```env
PORT=3000
QUARKUS_URL=http://localhost:8080
JWT_SECRET=your_secret_key
EMAIL_USER=your_email@example.com
EMAIL_PASSWORD=your_app_password
FRONTEND_URL=http://localhost:5173
```

## 📝 API Endpoints

### Authentication
- `POST /api/auth/signup` - User registration
- `POST /api/auth/login` - User login
- `GET /api/auth/verify?token={token}` - Email verification
- `POST /api/auth/logout` - User logout

### User
- `GET /api/user/profile` - Get user profile (requires JWT)
- `GET /api/user/status` - Get verification status (requires JWT)

## 🎯 Assignment Requirements Fulfilled

1. ✅ User signup with salted password encryption (BCrypt)
2. ✅ Email validation after signup
3. ✅ Conditional login messages based on verification status
4. ✅ Logout functionality with session clearing
5. ✅ Mocking for backend and frontend tests
6. ✅ Tech stack: Quarkus + PostgreSQL + React + Node + Maven

## 👨‍💻 Author

Vaibhav Gupta

## 📄 License

This project is created for educational purposes.
