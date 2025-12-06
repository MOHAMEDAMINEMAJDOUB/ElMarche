# 🐟 ElMarche - Electronic Fish Market

## 📌 Project Overview
**ElMarche** is a web-based electronic market system that simulates the traditional fish market of **Mellita**.  
The platform allows customers to browse fish products, place real orders, and optionally request delivery.  

This project was developed as part of an **Agile methodology coursework** under the supervision of the *Ministère de l'Enseignement Supérieur et de la Recherche Scientifique (Tunisia)*.

---

## 🚀 Features

### 🐠 Product Management
- Each product has a unique ID, name, creation date, price, and multimedia references (image, video, etc.).  
- Products belong to a species (`Espece`), which belongs to a family.  

### 👤 Client Management
- Each client has a unique code, name, address, email, and phone number.  
- Clients can browse products and place multiple orders.  

### 📦 Order & Delivery System
- Clients can place one or more orders (`Commande`) with multiple order lines (`LigneCommande`).  
- Orders include quantity, delivery choice (with location if required), packaging type, and discounts.  
- Status tracking: *encours, traitée, annulée*.  

### 🎞 Multimedia Support
- Products can be described by multimedia (images, videos, others).  

### ⚖️ Sales Unit
- All sales are measured by **kilogram**.  

---

## 🛠 Technology Stack

### Backend
- **Spring Boot** - Java framework for building the REST API
- **Maven** - Dependency management and build tool
- **JPA/Hibernate** - Object-relational mapping

### Frontend
- **Angular** - Modern web application framework
- **TypeScript** - Type-safe JavaScript
- **RxJS** - Reactive programming

---

## 📂 Project Structure

```
ElMarche/
├── src/                          # Backend (Spring Boot)
│   ├── main/
│   │   ├── java/
│   │   │   └── com/elmarche/
│   │   └── resources/
│   └── test/
├── frontend/                     # Frontend (Angular)
│   └── sea-market/
│       ├── src/
│       │   ├── app/
│       │   ├── assets/
│       │   └── environments/
│       └── angular.json
├── pom.xml                       # Maven configuration
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 18 or higher
- Maven 3.6+
- Angular CLI

### Backend Setup
```bash
# Navigate to project root
cd ElMarche

# Build the project
mvn clean install

# Run the Spring Boot application
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Frontend Setup
```bash
# Navigate to frontend directory
cd frontend/sea-market

# Install dependencies
npm install

# Run the development server
npm start
```

The frontend will start on `http://localhost:4200`

---

## 👥 Contributors

Developed by students as part of an Agile methodology coursework.

---

## 📄 License

This project is part of academic coursework.
