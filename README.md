# 🐟 Elmarché - Electronic Fish Market

## 📌 Project Overview
**Elmarché** is a web-based electronic market system that simulates the traditional fish market of **Mellita**.  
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
