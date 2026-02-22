# Product Inventory & Stock Management System - API Documentation

## Overview
This document contains the sample payloads for Postman testing and a list of all available REST endpoints.

## Base URL
`http://localhost:8080`

---

## 1. Product APIs

### A. Add Product
- **Endpoint:** `POST /api/products`
- **Request Body:**
```json
{
  "productCode": "LAP-001",
  "name": "Dell XPS 15",
  "description": "High performance laptop",
  "price": 1500.0,
  "totalStock": 100,
  "availableStock": 100,
  "lowStockThreshold": 10
}
```
- **Response:** `201 Created`

### B. Get All Products
- **Endpoint:** `GET /api/products`

### C. Get Product by ID
- **Endpoint:** `GET /api/products/1`

### D. Update Product
- **Endpoint:** `PUT /api/products/1`
- **Request Body:**
```json
{
  "productCode": "LAP-001-A",
  "name": "Dell XPS 15 - Updated",
  "description": "High performance laptop version 2",
  "price": 1600.0,
  "totalStock": 100,
  "availableStock": 100,
  "lowStockThreshold": 15
}
```
- **Response:** `200 OK`

### E. Delete Product
- **Endpoint:** `DELETE /api/products/1`
- **Note:** Will return `400 Bad Request` if the product has `availableStock > 0`.

### F. Search Products
- **Endpoint:** `GET /api/products/search?name=Laptop`
- **Endpoint:** `GET /api/products/search?minPrice=1000&maxPrice=2000`

### G. Get Low Stock Products
- **Endpoint:** `GET /api/products/low-stock`

---

## 2. Stock APIs

### A. Add Stock (IN)
- **Endpoint:** `POST /api/stock/in`
- **Request Body:**
```json
{
  "productId": 1,
  "quantity": 50
}
```
- **Response:** `201 Created`

### B. Remove Stock (OUT)
- **Endpoint:** `POST /api/stock/out`
- **Request Body:**
```json
{
  "productId": 1,
  "quantity": 10
}
```
- **Response:** `201 Created`
- **Note:** Will block operation if requested quantity exceeds `availableStock`.

### C. View All Transactions
- **Endpoint:** `GET /api/stock`

### D. View Transaction by ID
- **Endpoint:** `GET /api/stock/1`

### E. Cancel Transaction
- **Endpoint:** `PUT /api/stock/cancel/1`
- **Note:** Reverts the stock changes based on whether the original transaction was an IN or OUT, and marks the transaction as `CANCELLED`.
