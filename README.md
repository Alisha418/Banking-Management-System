# 🏦 Apex Banking System
> A high-integrity Java console application powered by MySQL and JDBC.

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/mysql-%234479A1.svg?style=for-the-badge&logo=mysql&logoColor=white)
![OOPs](https://img.shields.io/badge/OOPs-Principles-blue?style=for-the-badge)

---

### 🌟 Project Overview
Apex Banking System is designed to handle core banking operations with a focus on data integrity and secure access. It utilizes **Java Database Connectivity (JDBC)** to manage persistent records for users and transactions.

### ✨ Key Features
* **Admin Governance:** Secure login portal for system administrators.
* **User Management:** Comprehensive CRUD operations to add, update, and manage customer profiles.
* **Smart Transactions:** Automated logic for Deposits and Withdrawals with real-time balance validation.
* **Account Polymorphism:** Supports both **Saving** and **Current** accounts with unique behaviors.
* **Audit Logs:** Integrated transaction history for every account movement.

---

### 🛠️ Technical Stack
* **Language:** Java (JDK 8+)
* **Database:** MySQL 8.0
* **API:** JDBC (Java Database Connectivity)
* **Driver:** `com.mysql.cj.jdbc.Driver`

---

### 📂 Database Schema (`banking`)
The system relies on a relational structure:
- **Users Table:** Personal information and unique identifiers.
- **Accounts Table:** Balance tracking and account type classification.
- **Transaction Logs:** Time-stamped history of all financial activities.

---

### 🚀 Setup & Execution

#### 1. Database Setup
Import the database schema into your MySQL server:
```sql
CREATE DATABASE banking;
-- Run the provided SQL script to generate tables