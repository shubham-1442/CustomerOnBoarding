# 🏦 Customer Onboarding & KYC Verification System

## 📖 Overview
This project is a **microservices-based banking application** that enables customers to register, verify their identity (KYC), and automatically have a bank account created.  
Admins can review and either approve or decline KYC documents, and customers are notified of status changes via email.

---

## 📌 Key Features
- **Customer Registration** with secure OTP verification.
- **KYC Document Upload** for Aadhaar, PAN, and a personal photo.
- **Admin KYC Review** with secure JWT authentication.
- **Automatic Account Creation** upon successful KYC approval.
- **Email Notifications** for status updates.
- **Swagger API Documentation** for all microservices.

---

## 🛠 Technologies Used
- Java 21  
- Spring Boot 2.x  
- Maven 3.9+  
- Oracle 19c+ Database  
- Spring Data JPA (for database interaction)  
- Spring Security & JWT (for authentication and authorization)  
- Lombok (for concise model classes)  
- Swagger / OpenAPI 3 (for API documentation)  
- Git  

---

## 🏛 Microservices Architecture

The system is composed of multiple independent services that communicate with each other.  
This architecture provides scalability and flexibility.

| Service          | Port | Description                                 |
|------------------|------|---------------------------------------------|
| Customer Service | 8082 | Handles customer registration and OTP flow. |
| KYC Service      | 8083 | Manages document uploads and verification.   |
| Account Service  | 8081 | Creates and manages bank accounts.           |
| UI Service       | 8080 | (Optional) The front-end application.        |
| API Gateway      | 9090 | The single entry point for all services.     |

**Architecture Diagram:**  
![Architecture Diagram](architecture-diagram.png)

---

## 🗄 Database Schema

**ER Diagram:**  
![ER Diagram](er-diagram.png)

---

## 🚀 Getting Started

### 1️⃣ Prerequisites
- Java 21
- Maven 3.9+
- Oracle 19c+ Database
- Git
- Postman *(optional, recommended for API testing)*

---

### 2️⃣ Clone the Repository
```bash
git clone <your-repo-url>
cd <repo-folder>




## 🏛 Microservices Architecture

| Service           | Port  | Description                    |
|-------------------|-------|--------------------------------|
| Customer Service  | 8082  | Customer registration & OTP    |
| KYC Service       | 8083  | Document upload & verification |
| Account Service   | 8081  | Account creation & management  |
| UI Service        | 8080  | (Optional) Web UI              |
| API Gateway       | 9090  | Unified API access             |

Database: Oracle (Schema must be created manually)




## 🚀 Getting Started

### 1️⃣ Prerequisites
- Java 21
- Maven 3.9+
- Oracle 19c+
- Git
- Postman (optional)

---

### 2️⃣ Clone the Repository
```bash
git clone <your-repo-url>
cd <repo-folder>
##3️ Configure Database
Create schema and update application.properties in each microservice:
spring.datasource.url=jdbc:oracle:thin:@localhost:1521:xe
spring.datasource.username=bankapp
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
```
##4️⃣ Build All Services
```mvn clean install
Run Microservices
# Customer Service
cd customer-service
mvn spring-boot:run

# KYC Service
cd ../kyc-service
mvn spring-boot:run

# Account Service
cd ../account-service
mvn spring-boot:run

# API Gateway (optional)
cd ../api-gateway
mvn spring-boot:run
Or run from Eclipse:
Right-click → Run As → Java Application on the main class.
```
##API Workflow
###. Customer Registration
```POST /customer/register
{
  "fullName": "Shubham Shukla",
  "email": "ss144021@gmail.com",
  "phone": "7972271100",
  "dob": "2002-08-19",
  "address": "15/222, Indira Nagar Lucknow",
  "pan": "ABCDE1234F",
  "aadhar": "133456788909"
}

OTP Verification
GET /customer/verify-otp?customerId={id}&otp={otp}

3. KYC Document Upload
POST /kyc/submit
Content-Type: multipart/form-data
customerId: <id>
documentType1: AADHAR
aadharImage: <file>
documentType2: PAN
panImage: <file>
documentType3: PHOTO
personalImage: <file>

4)Admin Login (JWT)
POST /auth/login
{
  "username": "admin",
  "password": "admin123"
}

5. Admin Reviews KYC
Approve:PUT /kyc/verify/{kycId}
Authorization: Bearer <jwt_token>

Decline:PUT /kyc/decline/{kycId}?reason=<reason>
Authorization: Bearer <jwt_token>
```
## Access Points
```| Service          | URL                                                                            |
| ---------------- | ------------------------------------------------------------------------------ |
| API Gateway      | [http://localhost:9090](http://localhost:9090)                                 |
| Customer Swagger | [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html) |
| KYC Swagger      | [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) |
| Account Swagger  | [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) |

📥 Postman Collection
Open Postman

Click Import

Select the .json file from /postman folder

Test all APIs directly


