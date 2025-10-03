# 🍔 University Food Ordering System

## 📖 Overview
The **University Food Ordering System** is a Java-based application that simplifies food ordering for students, faculty, and cafeteria vendors.  
It allows users to browse menus, place orders, track deliveries, and manage credit-based payments.  
The system is built with **Object-Oriented Programming (OOP) principles** and uses **file-based data storage** (instead of a database) to comply with coursework requirements.

---

## 🎯 Objectives
- Automate food ordering in university campuses.
- Provide role-based access for **Admin, Vendor, Delivery Runner, and Customers**.
- Support credit-based payments with **top-up requests**.
- Use **file handling** for data persistence.
- Apply **OOP concepts**: Encapsulation, Inheritance, Abstraction, and Polymorphism.

---

## 👥 User Roles & Features

### 🛠️ Admin
- Manage Users (add, update, delete Customers, Vendors, Runners).  
- Approve **credit top-ups** for customers.  
- View notifications and system logs.  

### 🍽️ Vendor
- Manage menu items (add, update, delete food items).  
- Process customer orders (accept, update, complete).  
- View sales reports and customer reviews.  

### 🚚 Delivery Runner
- View and accept delivery tasks.  
- Update delivery status (**Picked Up / Delivered**).  
- Track task history and earnings.  

### 👤 Customer
- View menus and place food orders.  
- Track and close active orders.  
- Request **credit top-ups** from Admin.  
- Read/write reviews and check vendor ratings.  

---

## 🏗️ System Design

- **Class Diagram**: `User` superclass with subclasses: `Admin`, `Customer`, `Vendor`, `DeliveryRunner`.  
- **Core Classes**: `Menu`, `Order`, `Payment`, `Review`, `Notification`.  
- **Encapsulation**: Private variables with getters/setters (e.g., Customer credentials).  
- **Inheritance**: All roles inherit from `User`.  
- **Abstraction**: Abstract classes/interfaces for common methods (`loadRecord()`, `updateRecord()`).  
- **Polymorphism**: Subclasses override parent methods for role-specific behavior.  

---

## 💾 File-Based Data Storage
The system stores information in **text files**:
- `users.txt` → Stores Admin, Customers, Vendors, Delivery Runners.  
- `menu.txt` → Stores food items & prices.  
- `orders.txt` → Stores order records by status.  
- `reviews.txt` → Stores customer feedback.  
- `topup_requests.txt` → Tracks credit top-up requests.  
- `notifications.txt` → Logs system messages.  

**Advantages**: Simple, lightweight, easy to debug.  
**Limitations**: Not scalable, less secure, no concurrent multi-user support.  

---

## 🖼️ Screenshots (from project demo)
- Admin Dashboard  
- Manage Users  
- Credit Top-Up  
- Customer Dashboard (View Menu & Place Order)  
- Vendor Dashboard (Manage Menu Items)  
- Delivery Runner Dashboard (View & Accept Tasks)  

---

## ⚡ Additional Features
- Credit top-up request & approval system.  
- Delivery runner can check balance.  
- Full refund on order cancellation.  

---

## 🚫 Limitations
- File-based storage not scalable for large datasets.  
- No real-time synchronization (single-user access at a time).  
- Manual credit approval causes delays.  
- Basic UI/UX (no live dashboards/notifications).  

---

## ✅ Conclusion
The **University Food Ordering System** automates campus food services, reducing manual workload and improving efficiency.  
It applies **Java OOP principles** (Encapsulation, Inheritance, Abstraction, Polymorphism) effectively.  
Future improvements include:
- Migrating to a **database system** for scalability.  
- Enhancing **security & encryption**.  
- Adding **real-time notifications** and **modern UI**.  

---

## 👨‍💻 Team Members
- **Aayush Karn (NP069648)**  
- **Lonisha K.C. (NP069703)**  
- **Phurba Tamang (NP069722)**  

---

## 🛠️ Tech Stack
- **Language**: Java  
- **Paradigm**: Object-Oriented Programming (OOP)  
- **Data Storage**: File-based persistence (`.txt` files)  
- **Design Tools**: UML (Use Case & Class Diagrams)  

---
