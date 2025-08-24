# 🔐 React + Spring Boot Login System with AI Agent  

A simple and clean **Login System** built with **React frontend** and **Java Spring Boot backend**, now enhanced with an **AI Agent** that can analyze uploaded documents (PDF/DOCX) and answer queries.  

---

## ✨ Features  

✅ React frontend with modern UI  
✅ Java Spring Boot backend  
✅ MySQL database integration  
✅ JWT-based authentication  
✅ Responsive design  
✅ CORS enabled  
✅ 📄 File upload support (PDF/DOCX)  
✅ 🤖 AI Agent powered by Google Gemini API  
✅ 📊 Multi-document content analysis  
✅ 🧠 Natural Language Processing (NLP) for intelligent responses  

---

## 🛠 Tech Stack  

### Frontend  
- React 18  
- Axios for API calls  
- CSS with gradient styling  

### Backend  
- Java 17  
- Spring Boot 3.5.5  
- Spring Data JPA  
- Spring Security  
- MySQL Database  
- **AI & Document Processing:**  
  - Google Gemini AI API  
  - Apache PDFBox 2.0.29 (PDF text extraction)  
  - Apache POI 5.2.4 (DOCX support)  

---

## 📂 Project Structure  

login_page/
├── frontend/ # React application
│ ├── src/
│ │ ├── components/
│ │ │ ├── Login.js
│ │ │ ├── Dashboard.js
│ │ │ ├── AIChat.js # 🤖 AI Chat Interface
│ │ │ └── FileUpload.js # 📄 Document Upload
│ │ ├── public/
│ │ └── package.json
│
├── login-system/ # Spring Boot backend
│ ├── src/main/java/com/example/loginsystem/
│ │ ├── controller/
│ │ │ ├── AIController.java # 🤖 AI API endpoints
│ │ │ └── AuthController.java # 🔐 Authentication endpoints
│ │ ├── service/
│ │ │ ├── AIService.java # 🤖 Gemini AI integration
│ │ │ └── DocumentProcessingService.java # 📄 File processing logic
│ │ ├── config/ # Security + CORS Config
│ │ └── model/ # JPA Entities
│ ├── src/main/resources/
│ │ └── application.properties # 🔧 DB + AI API configuration
│ └── pom.xml # 📦 Dependencies
│
└── README.md

**Prerequisites**
Node.js (v16+)
Java 17+
Maven
MySQL Server
Google Gemini API Key (Get from Google AI Studio)

**application.properties**
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/logindb
spring.datasource.username=root
spring.datasource.password=yourpassword

# 🤖 AI Configuration (NEW!)
gemini.api.key=YOUR_GEMINI_API_KEY_HERE
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent

# File Upload Configuration
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=50MB

**Create Database**
CREATE DATABASE logindb;
USE logindb;
INSERT INTO users (username, password) VALUES ('admin', 'admin123'(or) 'bcrypt code');

**AI Document Search Features****
1. Multi-Document Upload**
Upload PDF, DOCX, DOC, and TXT files simultaneously
Real-time processing with progress indicators
Supports files up to 50MB each

**2. AI-Powered Chat Interface**
Ask natural language questions about your documents
Get intelligent responses that analyze all uploaded files
Cross-reference information across multiple documents
