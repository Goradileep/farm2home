# Farm2Home – farm-fresh produce delivered home

A microservices website built with **Java 17, Spring Boot 4.2, Hibernate ORM 7, Spring Cloud 2026.0**
and a **JSP + HTML + CSS + JavaScript** frontend.

## Architecture

```
                         Browser
                            │  http://localhost:8080
                            ▼
                  ┌───────────────────┐        ┌──────────────────────┐
                  │   api-gateway     │◄──────►│  discovery-server    │
                  │   :8080           │        │  (Eureka) :8761      │
                  └─┬─────┬─────┬─────┘        └──────────────────────┘
       /** (pages)  │     │     │  /api/**          ▲ every service registers here
          ┌─────────┘     │     └───────────────┐
          ▼               ▼                     ▼
   ┌────────────┐  ┌───────────────┐   ┌──────────────────┐
   │  web-ui    │  │ product-svc   │   │ delivery-service │
   │  JSP :8090 │  │ :8081  [H2]   │   │ (delivery_to_home│
   └────────────┘  └───────▲───────┘   │  :8083  [H2]     │
                           │ Feign     └────────▲─────────┘
                    ┌──────┴────────┐  Feign    │
                    │ order-service ├───────────┘
                    │ :8082  [H2]   │
                    └───────────────┘
```

| Module | Port | What it does |
|---|---|---|
| `discovery-server` | 8761 | Eureka service registry |
| `api-gateway` | 8080 | Spring Cloud Gateway – single entry point, routes `/api/products/**`, `/api/orders/**`, `/api/deliveries/**` and the UI |
| `auth-service` | 8084 | Login: admin (username/password from `auth-service/password.properties`) and customer (mobile + OTP); issues a signed login cookie |
| `product-service` | 8081 | Product catalogue – JPA/Hibernate entity `Product`, CRUD + stock |
| `order-service` | 8082 | Orders – `CustomerOrder` 1-N `OrderItem` (Hibernate cascade), calls product & delivery services with OpenFeign |
| `delivery_to_home` | 8083 | Delivery tracking – `Delivery` entity, status workflow, agent assignment (registered as `delivery-service`) |
| `web-ui` | 8090 | JSP pages + CSS + JS (shop, basket, order tracking, admin) |

Each data service owns **its own database** (database-per-service), so there are no cross-service foreign keys.

## Run it

Requirements: **JDK 17+** (Maven is not needed – the wrapper `mvnw.cmd` is included).

### Private configuration (not in git)

| File | Copy from | Purpose |
|---|---|---|
| `auth-service/password.properties` | `password.properties.example` | admin `username=password` (created automatically by `start-all.ps1` – change it!) |
| `auth-service/sms.properties` | `sms.properties.example` | SMS provider for OTP (optional) |
| `db.properties` | `db.properties.example` | cloud PostgreSQL connection (optional – H2 is used otherwise) |

In production also set the environment variable **`FARM2HOME_AUTH_SECRET`** (long random text) for
auth-service and api-gateway – it signs the login cookie.

```powershell
# from this folder
powershell -ExecutionPolicy Bypass -File .\start-all.ps1          # builds if needed, opens one window per service
powershell -ExecutionPolicy Bypass -File .\start-all.ps1 -Build   # force a rebuild
```

Wait about a minute, then open **http://localhost:8080**. Close the service windows to stop it.

To run one service manually: `.\mvnw.cmd -pl product-service spring-boot:run`
(start `discovery-server` first).

## Deploy to Render

This repository includes a Render Blueprint (`render.yaml`) and a Dockerfile for the full
microservices deployment. In Render, create a **Blueprint** from this repository and select
`render.yaml`. The Blueprint creates the public API gateway, private services, and a PostgreSQL
database. Open the public URL for `farm2home-gateway` after all services are healthy.

Before deploying, ensure the repository root in Render is the folder containing this README,
`render.yaml`, and `Dockerfile`. The Blueprint uses paid `0.5c-512mb` services and a
`0.1c-256mb` PostgreSQL instance; Render's free web-service tier cannot host this private
multi-service setup.

In the Render dashboard:

1. The Blueprint generates `FARM2HOME_AUTH_SECRET` for `farm2home-auth` and shares it with
   `farm2home-gateway`.
2. Add a secret file named `password.properties` to `farm2home-auth`, containing admin
   credentials in `username=password` format (for example, `admin=<your-strong-password>`).
   The auth service is configured to read `/etc/secrets/password.properties`.
3. If customer OTP login is needed, add an `sms.properties` secret file to `farm2home-auth`,
   set `SPRING_CONFIG_IMPORT=optional:file:/etc/secrets/sms.properties`, and enable OTP with
   `FARM2HOME_CUSTOMER_OTP_ENABLED=true`.

The three data services use separate PostgreSQL schemas (`products`, `orders`, and `delivery`)
inside the provisioned database. Product images are stored in PostgreSQL, so they persist across
deploys. Keep the Render database and its backups; the default local H2 files are not used in
this deployment.

## Login

Opening the site shows **Welcome to Farm2Home** with two options:

* **Login as Admin** – username + password. Accounts live in
  [`auth-service/password.properties`](auth-service/password.properties) as `username=password`
  (one per line; edits apply immediately, no restart). Default: `admin` / `admin@123` – change it.
* **Login as Customer** – name + 10-digit mobile number. The name is shown as "Welcome, &lt;name&gt;".
  Optional OTP verification: set `farm2home.customer.otp-enabled=true` in
  `auth-service/src/main/resources/application.properties`; the SMS provider is then chosen in
  [`auth-service/sms.properties`](auth-service/sms.properties) (`smsgate` = free Android phone gateway,
  `2factor`, `fast2sms`, `twilio`, or `console` for development).

## Order flow

1. Customer checks out with name, mobile, email and full address (house/street, area, city, state, pincode).
2. Order is **PENDING** – stock is reserved.
3. Admin (Dashboard → Orders) clicks **Approve** → **APPROVED** (a delivery record is created in delivery-service),
   or **Reject** → **CANCELLED** (stock returned).
4. **Mark shipped** → **SHIPPED**, then **Mark delivered** → **DELIVERED**.
5. The customer follows the status on *My orders*. Delivery agent / expected date are set on the Deliveries tab.

The api-gateway checks the signed `F2H_TOKEN` cookie on every request and enforces roles:
admins manage products/orders/deliveries; customers shop, order and see **only their own** orders.
The token secret `farm2home.auth.secret` must be the same in auth-service and api-gateway.

## Branches & versions

| Branch | Purpose |
|---|---|
| `main` | released, stable code – every release is tagged (`v1.0.0`, `v1.1.0`, …) |
| `develop` | ongoing work; feature branches (`feature/<name>`) are merged here, then `develop` is merged to `main` for a release |

Versions follow [Semantic Versioning](https://semver.org). The Maven version in the root `pom.xml`
matches the git tag; see [CHANGELOG.md](CHANGELOG.md).

## Pages

| URL | Who | Page |
|---|---|---|
| `/` | everyone | Welcome – choose Admin or Customer login |
| `/login/admin`, `/login/customer` | everyone | Login pages |
| `/shop` | logged in | Product grid, category filter, search, add to basket |
| `/cart` | customer | Basket – change quantities, checkout (cash on delivery) |
| `/track` | customer | My orders with delivery timeline |
| `/admin` | admin | Manage products, view orders, assign delivery agents / update status |
| `/logout` | logged in | Log out |

## REST API (through the gateway on :8080)

| Method | Path | |
|---|---|---|
| GET | `/api/products?category=&search=` | list products |
| GET/POST/PUT/DELETE | `/api/products[/{id}]` | CRUD |
| PUT | `/api/products/{id}/reduce-stock?quantity=` | used by order-service |
| GET | `/api/orders?phone=` | list orders |
| POST | `/api/orders` | place order `{customerName, phone, address, items:[{productId, quantity}]}` |
| GET | `/api/deliveries`, `/api/deliveries/order/{orderId}` | deliveries |
| PUT | `/api/deliveries/{id}` | `{status?, agentName?, estimatedDate?}` |

## Database

By default each service uses an **H2 file database** in its own `data/` folder (created on first start; sample
products are seeded automatically). H2 console: `http://localhost:8081/h2-console` (and 8082, 8083),
JDBC URL as in that service's `application.properties`, user `sa`, empty password.

**Switch to MySQL:** in each service's `src/main/resources/application.properties`, comment out the three H2
`spring.datasource.*` lines and uncomment the MySQL ones (set your username/password). The databases are
created automatically and Hibernate (`ddl-auto=update`) creates the tables.
