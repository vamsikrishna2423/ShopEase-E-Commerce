# ShopEase – E-Commerce Web Application

ShopEase is a full-stack e-commerce web application built using **Spring Boot, React, and MySQL**. It provides customers with an online shopping experience and administrators with tools to manage products, categories, and orders.

## Live Demo

- **Frontend:** https://shopease-frontend-iddo.onrender.com
- **Backend API:** https://shopease-backend-e2q5.onrender.com
- **Swagger API Documentation:** https://shopease-backend-e2q5.onrender.com/swagger-ui/index.html

## Technologies Used

### Frontend
- React.js
- Vite
- HTML5
- CSS3
- JavaScript
- Axios
- React Router DOM

### Backend
- Java
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- Maven

### Database and Deployment
- MySQL / TiDB Cloud
- Render
- Git and GitHub
- Docker

## Features

### Customer
- User registration and login
- JWT-based authentication
- Browse and search products
- View product details
- Shopping cart management
- Address management
- Place orders
- Cash on Delivery and mock online payment
- View order history and order details
- Cancel orders

### Admin
- Admin dashboard
- Product management (Add, Edit, Delete)
- Category management
- Order management
- Update order status

## Project Structure

```text
ShopEase/
├── src/                  # Spring Boot backend
├── frontend/              # React frontend
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   └── services/
│   └── package.json
├── pom.xml
├── Dockerfile
├── .gitignore
└── README.md
```

## Running the Project Locally

### Prerequisites
- Java JDK
- Maven
- Node.js and npm
- MySQL

### 1. Clone the repository

```bash
git clone https://github.com/vamsikrishna2423/ShopEase-E-Commerce.git
cd ShopEase-E-Commerce
```

### 2. Configure the backend

Configure your database connection and JWT secret using environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/shopease_db
DB_USERNAME=root
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

Start the Spring Boot backend:

```bash
mvn spring-boot:run
```

Backend runs at:

`http://localhost:8080`

### 3. Run the frontend

Open a new terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at:

`http://localhost:5173`

## Important Note

The online payment functionality is a mock implementation for demonstration purposes. No real payments are processed.

## Author

**A. Sri Vamsi Krishna**

GitHub: [vamsikrishna2423](https://github.com/vamsikrishna2423)

---

If you find this project useful, feel free to explore the repository!