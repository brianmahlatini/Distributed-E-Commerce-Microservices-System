# Distributed E-Commerce Microservices System

An Amazon-style full-stack e-commerce backend and dashboard built with Spring Boot microservices, Kafka event-driven workflows, Stripe Checkout payments, MinIO image storage, and a TypeScript React frontend.

This project is designed as a senior-level portfolio system. It demonstrates service decomposition, role-based access, asynchronous communication, API Gateway routing, product media handling, payment orchestration, and Dockerized infrastructure.

## Screenshots

### Public Marketplace Before Login

Visitors can browse products, pictures, prices, categories, and descriptions before choosing an account.

![Public marketplace with products and login panel](docs/images/public-marketplace.png)

### Buyer Dashboard

Buyers can browse catalog products, add products to cart, and continue to Stripe Checkout.

![Buyer marketplace dashboard](docs/images/buyer-dashboard.png)

### Seller Workspace

Sellers can publish products, set initial stock, and upload product pictures.

![Seller product and image upload workspace](docs/images/seller-workspace.png)

### Admin Console

Admins can view users, orders, payments, and the product catalog.

![Admin console dashboard](docs/images/admin-console.png)

## Core Features

- Public product browsing before login.
- Account registration with role selection: `ADMIN`, `BUYER`, or `SELLER`.
- First registered account is automatically promoted to admin.
- JWT-based authentication through the API Gateway.
- Role-aware dashboards for admins, sellers, and buyers.
- Seller product publishing with product image upload.
- Product images stored in MinIO, not inside the database.
- Product catalog stored in MongoDB.
- Users, orders, inventory, and payments stored in PostgreSQL.
- Kafka topics for event-driven product, order, and payment workflows.
- Stripe Checkout integration for real test-mode payment flow.
- Docker Compose orchestration for the full local system.
- TypeScript React frontend with pages, layouts, context, typed API client, and reusable components.

## Architecture

```text
                          +----------------------+
                          |  React + TypeScript  |
                          |  Frontend / Nginx    |
                          +----------+-----------+
                                     |
                                     v
                          +----------------------+
                          | Spring Cloud Gateway |
                          | JWT validation       |
                          +----------+-----------+
                                     |
       +-----------------------------+------------------------------+
       |                             |                              |
       v                             v                              v
+--------------+             +----------------+              +---------------+
| User Service |             | Product Service|              | Order Service |
| PostgreSQL   |             | MongoDB + MinIO|              | PostgreSQL    |
+--------------+             +-------+--------+              +-------+-------+
                                      |                               |
                                      | product.created              | order.created
                                      v                               v
                              +---------------+              +----------------+
                              | Inventory     |              | Payment Service|
                              | PostgreSQL    |              | Stripe + Kafka |
                              +---------------+              +----------------+
                                                                      |
                                                                      | payment.succeeded
                                                                      | payment.failed
                                                                      v
                                                              +---------------+
                                                              | Order Service |
                                                              | status update |
                                                              +---------------+
```

## Technology Stack

### Backend

- Java 21
- Spring Boot 3
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Cloud Config Server
- Spring Data JPA
- Spring Data MongoDB
- Spring Kafka
- JWT authentication with `jjwt`
- Stripe Java SDK
- PostgreSQL
- MongoDB
- Kafka
- Redis
- MinIO

### Frontend

- React
- TypeScript
- Vite
- React Router
- Lucide React icons
- CSS modules by feature-style organization through reusable classes
- Nginx container for production serving

### DevOps

- Docker
- Docker Compose
- Service discovery with Eureka
- Environment-driven configuration

## Microservices

### API Gateway

Folder: `backend/api-gateway`

Responsibilities:

- Single public entry point on port `8080`.
- Routes traffic to backend services.
- Validates JWT tokens.
- Adds authenticated user headers:
  - `X-User-Id`
  - `X-User-Email`
  - `X-User-Role`
- Allows public access to:
  - `POST /api/users/register`
  - `POST /api/users/login`
  - `GET /api/products`
  - `POST /api/payments/webhook`

### Service Discovery

Folder: `backend/service-discovery`

Responsibilities:

- Runs Eureka on port `8761`.
- Allows services to register dynamically.
- Enables Gateway and services to communicate by service name.

### Config Server

Folder: `backend/config-server`

Responsibilities:

- Runs Spring Cloud Config Server on port `8888`.
- Reads local config from `backend/config-repo`.
- Centralizes shared operational configuration.

### User Service

Folder: `backend/user-service`

Responsibilities:

- Register users.
- Login users.
- Issue JWT tokens.
- Store users in PostgreSQL.
- Promote the first registered user to `ADMIN`.
- Return current user profile.
- Allow admins to list all users.

Roles:

- `ADMIN`
- `BUYER`
- `SELLER`

### Product Service

Folder: `backend/product-service`

Responsibilities:

- Store catalog products in MongoDB.
- Let sellers and admins create products.
- Let sellers upload product images.
- Store image files in MinIO.
- Publish `product.created` events to Kafka.
- Expose public product browsing through `GET /api/products`.

### Inventory Service

Folder: `backend/inventory-service`

Responsibilities:

- Store stock records in PostgreSQL.
- Listen to `product.created` Kafka events.
- Create initial inventory records.
- Reserve inventory during checkout.
- Allow sellers/admins to set stock.

### Order Service

Folder: `backend/order-service`

Responsibilities:

- Create buyer orders.
- Reserve inventory before payment.
- Persist order records in PostgreSQL.
- Request Stripe Checkout creation from Payment Service.
- Publish `order.created` events.
- Listen to payment result events.
- Update order status to `CONFIRMED` or `CANCELLED`.

Order statuses:

- `PENDING_PAYMENT`
- `CONFIRMED`
- `CANCELLED`

### Payment Service

Folder: `backend/payment-service`

Responsibilities:

- Create Stripe Checkout Sessions.
- Store payment records in PostgreSQL.
- Receive Stripe webhooks.
- Publish Kafka events:
  - `payment.succeeded`
  - `payment.failed`
- Allow admins to list payments.

Payment statuses:

- `PENDING`
- `SUCCEEDED`
- `FAILED`

## Event-Driven Flow

### Product Creation

```text
Seller creates product
        |
        v
Product Service saves product in MongoDB
        |
        v
Product Service publishes product.created
        |
        v
Inventory Service creates stock record
```

### Checkout and Payment

```text
Buyer checks out
        |
        v
Order Service reserves inventory
        |
        v
Order Service creates order as PENDING_PAYMENT
        |
        v
Order Service asks Payment Service for Stripe Checkout Session
        |
        v
Buyer pays on Stripe-hosted Checkout page
        |
        v
Stripe sends webhook to Payment Service
        |
        v
Payment Service publishes payment.succeeded or payment.failed
        |
        v
Order Service updates order status
```

## Frontend Structure

The frontend was split into TypeScript pages, layouts, context, typed models, and reusable components.

```text
frontend/
  Dockerfile
  index.html
  nginx.conf
  package.json
  tsconfig.json
  src/
    App.tsx
    main.tsx
    styles.css
    vite-env.d.ts
    api/
      client.ts
    components/
      AuthForm.tsx
      Brand.tsx
      DataTable.tsx
      Metric.tsx
      Notice.tsx
      ProductGrid.tsx
      ProductList.tsx
      ProductMedia.tsx
    context/
      AuthContext.tsx
    data/
      featuredProducts.ts
    layouts/
      DashboardLayout.tsx
    pages/
      AdminPage.tsx
      BuyerPage.tsx
      DashboardPage.tsx
      PublicMarketplacePage.tsx
      SellerPage.tsx
    types/
      domain.ts
```

## Backend Structure

```text
backend/
  api-gateway/
  config-repo/
  config-server/
  inventory-service/
  order-service/
  payment-service/
  product-service/
  service-discovery/
  user-service/
infra/
  postgres-init.sql
docker-compose.yml
.env.example
README.md
```

## Full Project Structure

```text
Distributed-E-Commerce-Microservices-System/
  backend/
    api-gateway/
      src/main/java/com/example/ecommerce/gateway/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    config-server/
      src/main/java/com/example/ecommerce/config/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    config-repo/
      application.yml
    service-discovery/
      src/main/java/com/example/ecommerce/discovery/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    user-service/
      src/main/java/com/example/ecommerce/user/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    product-service/
      src/main/java/com/example/ecommerce/product/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    inventory-service/
      src/main/java/com/example/ecommerce/inventory/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    order-service/
      src/main/java/com/example/ecommerce/order/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
    payment-service/
      src/main/java/com/example/ecommerce/payment/
      src/main/resources/application.yml
      Dockerfile
      pom.xml
  frontend/
    src/
    Dockerfile
    nginx.conf
    package.json
    tsconfig.json
  infra/
    postgres-init.sql
  docs/
    images/
  docker-compose.yml
  .env.example
  .gitignore
  README.md
```

## Required Environment Variables

Create a local `.env` file from `.env.example`.

```env
STRIPE_SECRET_KEY=sk_test_your_rotated_secret_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_signing_secret
PAYMENT_SUCCESS_URL=http://localhost:5173
PAYMENT_CANCEL_URL=http://localhost:5173
```

Do not commit real Stripe keys. If a secret key was ever pasted into a chat, screenshot, issue, or commit, rotate it in Stripe.

## Running Locally

Start the full system:

```powershell
docker compose up --build
```

Open:

```text
Frontend:      http://localhost:5173
API Gateway:   http://localhost:8080
Eureka:        http://localhost:8761
Config Server: http://localhost:8888
MinIO Console: http://localhost:9001
```

MinIO local credentials:

```text
Username: minioadmin
Password: minioadmin
```

Stop the system:

```powershell
docker compose down
```

## Stripe Local Webhook Setup

Install and login to the Stripe CLI, then forward webhooks:

```powershell
stripe listen --forward-to localhost:8080/api/payments/webhook
```

Stripe will print a webhook signing secret that starts with `whsec_`. Add that value to `.env`:

```env
STRIPE_WEBHOOK_SECRET=whsec_your_value_here
```

Restart the payment service after changing `.env`:

```powershell
docker compose up -d payment-service
```

## Main API Routes

### Auth and Users

```http
POST /api/users/register
POST /api/users/login
GET  /api/users/me
GET  /api/users
```

### Products

```http
GET  /api/products
GET  /api/products/mine
POST /api/products
POST /api/products/{id}/images
```

### Inventory

```http
GET  /api/inventory/{productId}
POST /api/inventory
POST /api/inventory/reserve
```

### Orders

```http
POST /api/orders
GET  /api/orders/mine
GET  /api/orders
```

### Payments

```http
GET  /api/payments
POST /api/payments/checkout
POST /api/payments/webhook
```

## Role Workflows

### Admin

1. Register the first account or choose `Admin` during registration.
2. Login.
3. View users, orders, payments, and catalog data.

### Seller

1. Register as `Seller`.
2. Create a product with name, category, description, price, and initial stock.
3. Upload one or more images for that product.
4. Product becomes visible in the public marketplace and buyer dashboard.

### Buyer

1. Browse products before login.
2. Register or login as `Buyer`.
3. Add products to cart.
4. Checkout through Stripe.
5. Order status updates after Stripe webhook confirmation.

## Data Storage

```text
PostgreSQL
  users_db       -> users
  inventory_db   -> stock records
  orders_db      -> orders and order lines
  payments_db    -> payment records

MongoDB
  products_db    -> product catalog documents

MinIO
  product-images -> uploaded seller product pictures

Kafka
  product.created
  order.created
  payment.succeeded
  payment.failed
```

## Senior Engineering Signals

- Microservice boundaries by business capability.
- API Gateway authentication and routing.
- Service discovery with Eureka.
- Event-driven workflows using Kafka.
- Separate persistence stores per service.
- Object storage for media instead of database blobs.
- Stripe-hosted Checkout for safer payment handling.
- Webhook-driven payment confirmation.
- Role-based frontend and backend access control.
- Typed frontend domain models.
- Dockerized local development environment.

## Notes

- The public marketplace includes featured products when the database has no seller-created products yet.
- Real seller-created products replace the featured catalog automatically.
- Uploaded product images are served from MinIO.
- Stripe images must be public HTTPS URLs to appear on Stripe Checkout; local MinIO URLs are intentionally not sent as Stripe product images.

