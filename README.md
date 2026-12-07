# Warehouse & Supply Chain Management System

An MCA Advanced Database Management System (ADBMS)
academic project designed to manage warehouse operations,
inventory, suppliers, customers and supply chain transactions.

## Features

- User login and registration
- Warehouse management
- Product and category management
- Inventory tracking
- Low-stock monitoring
- Supplier and customer management
- Purchase order management
- Sales order management
- Stock-in and stock-out transactions
- Dashboard and summary reports

## Technology Stack

- Frontend: HTML, CSS, JavaScript
- Backend: Java 21, Spring Boot 4.1.1
- Database: MySQL 8.0
- ORM: Hibernate and Spring Data JPA
- API: REST API
- Build Tool: Maven
- Password Security: Spring Security Crypto

## Database Design

The system uses a relational database named warehouse_db
containing 12 tables:

- users
- warehouses
- categories
- products
- inventory
- suppliers
- customers
- purchase_orders
- purchase_order_items
- sales_orders
- sales_order_items
- stock_transactions

## Prerequisites

- Java Development Kit 21
- MySQL Server
- Maven or included Maven Wrapper
- Modern web browser

## Database Setup

For a fresh installation, import schema.sql:

    sudo mysql < schema.sql

WARNING: Do not import the schema into an existing
database containing important records.

Create a MySQL user with access to warehouse_db.

The schema contains database structure only.
Existing customer records and user accounts are excluded.

## Running the Application

Start the Spring Boot backend:

    chmod +x start.sh
    ./start.sh

Enter your MySQL username and password when prompted.

The backend runs at:

    http://localhost:8080

Open front end/login.html in your browser.

For a fresh database, use the registration page
to create an application account.

## Security

Database credentials are supplied through environment variables:

- WAREHOUSE_DB_USER
- WAREHOUSE_DB_PASSWORD

Actual database passwords are not stored in the
Spring Boot configuration.

## Database Concepts Implemented

- Relational database design
- Primary and foreign keys
- CRUD operations
- Entity relationships
- SQL queries
- Database constraints
- Inventory and transaction management

## Project Structure

    warehouse-supply-chain-management/
    |-- front end/
    |   |-- login.html
    |   |-- create-account.html
    |   |-- dashboard.html
    |-- warehouse-management/
    |   |-- src/
    |   |-- pom.xml
    |   |-- mvnw
    |   |-- mvnw.cmd
    |-- schema.sql
    |-- start.sh
    |-- .gitignore
    |-- README.md

## Author

Anand Krishna V H

MCA - Advanced Database Management System Project

## Project Status

Academic project developed for local demonstration.
Not intended for production deployment.
