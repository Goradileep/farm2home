# Changelog

All notable changes to Farm2Home are documented here.
Versions follow [Semantic Versioning](https://semver.org): MAJOR.MINOR.PATCH.

## [1.0.0] - 2026-12-04

First release.

### Architecture
- Spring Boot 4.2, Spring Cloud 2026.0, Hibernate ORM 7, Java 17
- Microservices: discovery-server (Eureka), api-gateway (Spring Cloud Gateway), auth-service,
  product-service, order-service, delivery-service (`delivery_to_home`), web-ui (JSP)
- Database per service (schema per service on PostgreSQL); H2 for local development

### Features
- Welcome page with **Login as Admin** (username/password from `password.properties`) and
  **Login as Customer** (name + mobile number; optional SMS OTP)
- Shop with categories, search and product photos (auto-rotated, cropped to 4:3, resized to 800x600)
- Basket and checkout with name, mobile, email and full address (street, area, city, state, pincode)
- Order workflow: **Pending -> Approved -> Shipped -> Delivered** (or Cancelled, stock returned)
- Admin dashboard: approve / ship / deliver orders, manage products and images, assign delivery agents
- "My orders" page with status timeline
- SMS providers for OTP: SMS Gateway for Android (free), 2Factor, Fast2SMS, Twilio
- Cloud PostgreSQL support via one shared `db.properties`
