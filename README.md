# Distributed E-Commerce Microservices System

Distributed E-Commerce Microservices System is a full-stack, Amazon-style commerce platform with separate buyer, seller, and admin experiences. It uses a React + TypeScript frontend, Spring Boot microservices, Spring Cloud Gateway, Eureka service discovery, PostgreSQL, MongoDB, Kafka, Redis, MinIO image storage, Stripe Checkout, and Docker Compose.

The goal of this project is to demonstrate production-style backend architecture: independent services, API Gateway routing, JWT authentication, role-based access, event-driven communication, dedicated databases per service, object storage for product media, and a frontend that cleanly separates pages, layouts, context, components, API helpers, and shared types.

## Features

- Public storefront where visitors can see product pictures, prices, categories, and descriptions before login.
- Register/login flow with role selection for `ADMIN`, `SELLER`, and `BUYER`.
- First registered account is automatically promoted to `ADMIN`.
- Admin dashboard for users, orders, payments, and catalog visibility.
- Seller workspace for product creation, inventory setup, and product image upload.
- Buyer marketplace for browsing products, adding items to cart, and starting checkout.
- Product images uploaded through the backend and stored in MinIO.
- Product catalog persisted in MongoDB.
- User, inventory, order, and payment data persisted in PostgreSQL.
- Kafka event flow for product creation, inventory creation, order creation, and payment status updates.
- Stripe Checkout session creation through the payment service.
- Stripe webhook endpoint for payment success/failure processing.
- Eureka service discovery and Spring Cloud Gateway routing.
- Redis service included for cache/future production extension.
- Dockerized frontend, backend services, databases, broker, cache, and object storage.
- TypeScript React frontend with reusable components and route-based pages.

## Screenshots

### Public Marketplace

The public marketplace is visible before login. Visitors can inspect product images, prices, categories, and descriptions before choosing an account.

![Public marketplace with product cards and account access panel](docs/images/public-marketplace.png)

### Buyer Dashboard

Buyers can browse the product catalog, add products to the cart, and proceed to Stripe Checkout.

![Buyer dashboard with product catalog and cart](docs/images/buyer-dashboard.png)

### Seller Workspace

Sellers can publish products, define initial stock, and upload product pictures.

![Seller workspace with product form and image upload](docs/images/seller-workspace.png)

### Admin Console

Admins can view platform users, orders, payment records, and catalog information.

![Admin console with users, orders, payments, and catalog panels](docs/images/admin-console.png)

## User Roles

### Admin

- The first registered account becomes an admin automatically.
- Admins can also be selected from the registration dropdown in this portfolio build.
- Admins can access the admin console.
- Admins can view all users.
- Admins can view all orders.
- Admins can view payment records.
- Admins can inspect catalog products.

### Seller

- Sellers can access the seller workspace.
- Sellers can create products with name, category, description, price, and initial inventory.
- Sellers can upload product pictures.
- Product images are stored in MinIO.
- Product metadata is stored in MongoDB.
- Product creation publishes a Kafka event so inventory records can be created asynchronously.

### Buyer

- Buyers can browse products before or after login.
- Buyers can add products to cart.
- Buyers can create orders.
- Checkout reserves inventory before payment.
- Checkout redirects to Stripe-hosted Checkout.
- Payment status is updated through Stripe webhooks and Kafka events.

## Authentication Flow

1. Registration accepts name, email, password, and selected role.
2. The first registered user is assigned `ADMIN`.
3. Passwords are hashed with BCrypt before storage.
4. Login returns a signed JWT.
5. The React frontend stores the session in local storage.
6. API Gateway validates the JWT for protected routes.
7. API Gateway forwards user context to services through headers:
   - `X-User-Id`
   - `X-User-Email`
   - `X-User-Role`
8. Services apply role checks using those headers.

Public routes:

```text
POST /api/users/register
POST /api/users/login
GET  /api/products
POST /api/payments/webhook
```

## Tech Stack

### Frontend

- React
- TypeScript
- Vite
- React Router
- Lucide React icons
- CSS
- Nginx container for serving the built frontend

### Backend

- Java 21
- Spring Boot 3
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Cloud Config Server
- Spring Data JPA
- Spring Data MongoDB
- Spring Kafka
- Spring Security password hashing
- JWT with `jjwt`
- Stripe Java SDK
- MinIO Java SDK

### Infrastructure

- PostgreSQL
- MongoDB
- Kafka
- Zookeeper
- Redis
- MinIO
- Docker
- Docker Compose

## Architecture

```text
React + TypeScript Frontend
        |
        v
Spring Cloud API Gateway
        |
        +--------------------+--------------------+--------------------+
        |                    |                    |                    |
        v                    v                    v                    v
  User Service        Product Service      Order Service       Payment Service
  PostgreSQL          MongoDB + MinIO      PostgreSQL          PostgreSQL + Stripe
        |                    |                    |                    |
        |                    v                    v                    v
        |             product.created       order.created       payment events
        |                    |                    |                    |
        +--------------------+--------------------+--------------------+
                             |
                             v
                      Inventory Service
                      PostgreSQL
```

## Event-Driven Workflows

### Product Creation Flow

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
Inventory Service receives product.created
        |
        v
Inventory Service creates initial stock row in PostgreSQL
```

### Checkout Flow

```text
Buyer clicks Checkout
        |
        v
Order Service receives cart items
        |
        v
Order Service calls Inventory Service to reserve stock
        |
        v
Order Service creates order as PENDING_PAYMENT
        |
        v
Order Service asks Payment Service to create Stripe Checkout Session
        |
        v
Frontend redirects buyer to Stripe Checkout URL
```

### Stripe Payment Flow

```text
Buyer completes Stripe Checkout
        |
        v
Stripe sends webhook to /api/payments/webhook
        |
        v
Payment Service verifies webhook signature
        |
        v
Payment Service marks payment as SUCCEEDED or FAILED
        |
        v
Payment Service publishes payment.succeeded or payment.failed
        |
        v
Order Service consumes payment event
        |
        v
Order Service updates order to CONFIRMED or CANCELLED
```

## Project Structure

```text
DISTRIBUTED E-COMMERCE MICROSERVICES SYSTEM/
  backend/
    api-gateway/
      Dockerfile                                      Container build for Spring Cloud Gateway
      pom.xml                                         Maven dependencies for Gateway, Eureka client, JWT
      src/main/java/com/example/ecommerce/gateway/
        ApiGatewayApplication.java                    Gateway application entry point
        JwtRelayFilter.java                           JWT validation and authenticated header relay
      src/main/resources/
        application.yml                               Gateway port, CORS, Eureka, and service routes

    config-repo/
      application.yml                                 Shared config values exposed by Config Server

    config-server/
      Dockerfile                                      Container build for Spring Cloud Config Server
      pom.xml                                         Maven dependencies for Config Server and Eureka client
      src/main/java/com/example/ecommerce/config/
        ConfigServerApplication.java                  Config Server application entry point
      src/main/resources/
        application.yml                               Config Server native repository setup

    service-discovery/
      Dockerfile                                      Container build for Eureka Server
      pom.xml                                         Maven dependencies for Eureka Server
      src/main/java/com/example/ecommerce/discovery/
        ServiceDiscoveryApplication.java              Eureka Server entry point
      src/main/resources/
        application.yml                               Eureka server port and registration settings

    user-service/
      Dockerfile                                      Container build for user service
      pom.xml                                         Spring Web, JPA, Security, PostgreSQL, JWT dependencies
      src/main/java/com/example/ecommerce/user/
        AppUser.java                                  PostgreSQL user entity
        JwtService.java                               JWT creation service
        SecurityConfig.java                           Password encoder and security filter chain
        UserController.java                           Register, login, profile, and admin user APIs
        UserRepository.java                           Spring Data JPA user repository
        UserRole.java                                 ADMIN, BUYER, SELLER role enum
        UserServiceApplication.java                   User service entry point
      src/main/resources/
        application.yml                               Datasource, JPA, Eureka, and JWT settings

    product-service/
      Dockerfile                                      Container build for product service
      pom.xml                                         Spring Web, MongoDB, Kafka, MinIO dependencies
      src/main/java/com/example/ecommerce/product/
        KafkaConfig.java                              product.created topic definition
        Product.java                                  MongoDB product document
        ProductController.java                        Catalog, seller product create, image upload APIs
        ProductRepository.java                        Spring Data MongoDB repository
        ProductServiceApplication.java                Product service entry point
        StorageService.java                           MinIO bucket setup and image upload logic
      src/main/resources/
        application.yml                               Mongo, Kafka, Eureka, and MinIO settings

    inventory-service/
      Dockerfile                                      Container build for inventory service
      pom.xml                                         Spring Web, JPA, Kafka, PostgreSQL dependencies
      src/main/java/com/example/ecommerce/inventory/
        InventoryController.java                      Stock read, stock set, and reservation APIs
        InventoryItem.java                            PostgreSQL inventory entity with optimistic version
        InventoryRepository.java                      Spring Data JPA inventory repository
        InventoryServiceApplication.java              Inventory service entry point
        ProductCreatedConsumer.java                   Kafka consumer for product.created events
      src/main/resources/
        application.yml                               Datasource, Kafka consumer, and Eureka settings

    order-service/
      Dockerfile                                      Container build for order service
      pom.xml                                         Spring Web, WebFlux, JPA, Kafka, LoadBalancer dependencies
      src/main/java/com/example/ecommerce/order/
        KafkaConfig.java                              order/payment Kafka topic definitions
        OrderController.java                          Order creation, inventory reserve, Stripe checkout APIs
        OrderLine.java                                Embedded order item value object
        OrderRecord.java                              PostgreSQL order entity
        OrderRepository.java                          Spring Data JPA order repository
        OrderServiceApplication.java                  Order service entry point
        OrderStatus.java                              PENDING_PAYMENT, CONFIRMED, CANCELLED enum
        PaymentEventConsumer.java                     Kafka consumer for payment result events
        WebClientConfig.java                          Load-balanced WebClient setup
      src/main/resources/
        application.yml                               Datasource, Kafka, and Eureka settings

    payment-service/
      Dockerfile                                      Container build for payment service
      pom.xml                                         Spring Web, JPA, Kafka, PostgreSQL, Stripe dependencies
      src/main/java/com/example/ecommerce/payment/
        PaymentController.java                        Stripe Checkout, webhook, and admin payment APIs
        PaymentRecord.java                            PostgreSQL payment entity
        PaymentRepository.java                        Payment repository with session/order lookups
        PaymentServiceApplication.java                Payment service entry point
        PaymentStatus.java                            PENDING, SUCCEEDED, FAILED enum
      src/main/resources/
        application.yml                               Datasource, Kafka, Eureka, and Stripe settings

  frontend/
    Dockerfile                                        Builds Vite app and serves it with Nginx
    index.html                                        Vite HTML entry
    nginx.conf                                        Nginx SPA fallback config
    package.json                                      React, TypeScript, Vite, Router dependencies
    package-lock.json                                 Locked frontend dependency versions
    tsconfig.json                                     Strict TypeScript configuration
    src/
      App.tsx                                         Route tree and dashboard data loading
      main.tsx                                        React root, BrowserRouter, AuthProvider
      styles.css                                      Global UI styles
      vite-env.d.ts                                   Vite TypeScript environment declarations
      api/
        client.ts                                     Typed browser API helper with JWT header support
      components/
        AuthForm.tsx                                  Login/register form with role dropdown
        Brand.tsx                                     App brand block
        DataTable.tsx                                 Generic admin table display
        Metric.tsx                                    Dashboard metric card
        Notice.tsx                                    Reusable notification component
        ProductGrid.tsx                               Product card grid with image and price display
        ProductList.tsx                               Compact product list with thumbnails
        ProductMedia.tsx                              Product image and thumbnail rendering
      context/
        AuthContext.tsx                               Session state, login persistence, logout handling
      data/
        featuredProducts.ts                           Public fallback products with image URLs and prices
      layouts/
        DashboardLayout.tsx                           Sidebar, profile, refresh, sign-out shell
      pages/
        AdminPage.tsx                                 Admin dashboard panels
        BuyerPage.tsx                                 Buyer catalog, cart, checkout
        DashboardPage.tsx                             Role-based dashboard redirect
        PublicMarketplacePage.tsx                     Storefront before login plus access panel
        SellerPage.tsx                                Seller product creation and image upload
      types/
        domain.ts                                     Shared frontend domain types

  infra/
    postgres-init.sql                                 Creates users, inventory, orders, payments databases

  docs/
    images/
      public-marketplace.png                          README screenshot: public marketplace before login
      buyer-dashboard.png                             README screenshot: buyer dashboard
      seller-workspace.png                            README screenshot: seller workspace
      admin-console.png                               README screenshot: admin console

  .env.example                                        Stripe environment variable template
  .gitignore                                          Ignored local/build files
  docker-compose.yml                                  Full local stack orchestration
  README.md                                           Project documentation
```

## Data Storage

### PostgreSQL

PostgreSQL stores relational service data in separate databases:

```text
users_db
  app_users

inventory_db
  inventory_item

orders_db
  orders
  order_lines

payments_db
  payment_record
```

### MongoDB

MongoDB stores catalog data:

```text
products_db
  products
    id
    sellerId
    name
    description
    category
    price
    imageUrls
    createdAt
```

### MinIO

MinIO stores seller product image files:

```text
product-images/
  uploaded product files
```

The product service stores image URLs in MongoDB after upload.

### Kafka

Kafka coordinates asynchronous workflows:

```text
product.created       Product Service -> Inventory Service
order.created         Order Service -> Payment workflow observability
payment.succeeded     Payment Service -> Order Service
payment.failed        Payment Service -> Order Service
```

### Redis

Redis is included in Docker Compose for cache and future production extensions. It is currently wired as infrastructure and can be used for catalog cache, rate-limit state, or distributed locks.

## Product Catalog

The public frontend shows product cards before login. Each card includes:

- Product image
- Category
- Product name
- Description
- Price
- Login action

When seller-created products exist in MongoDB, those are shown. When the database is empty, the frontend displays typed featured products from:

```text
frontend/src/data/featuredProducts.ts
```

Seller-created product images are uploaded through:

```http
POST /api/products/{id}/images
```

The product service stores those image files in MinIO and appends the public image URL to the MongoDB product document.

## Environment Setup

Create a local `.env` file from `.env.example`:

```powershell
Copy-Item .env.example .env
```

Environment variables:

```env
STRIPE_SECRET_KEY=sk_test_your_rotated_secret_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_signing_secret
PAYMENT_SUCCESS_URL=http://localhost:5173
PAYMENT_CANCEL_URL=http://localhost:5173
```

Do not commit real Stripe keys. If a key was pasted into chat, screenshots, issues, commits, or logs, rotate it in Stripe.

Docker Compose provides internal container URLs for databases and services:

```text
PostgreSQL: postgres:5432
MongoDB:    mongo:27017
Kafka:      kafka:29092
Redis:      redis:6379
MinIO:      minio:9000
Eureka:     service-discovery:8761
Gateway:    api-gateway:8080
```

## Run With Docker

Start the full stack:

```powershell
docker compose up --build
```

Run in the background:

```powershell
docker compose up --build -d
```

Open:

```text
Frontend:       http://localhost:5173
API Gateway:    http://localhost:8080
Eureka:         http://localhost:8761
Config Server:  http://localhost:8888
MinIO Console:  http://localhost:9001
```

MinIO credentials:

```text
Username: minioadmin
Password: minioadmin
```

Check containers:

```powershell
docker compose ps
```

Stop containers:

```powershell
docker compose down
```

## Useful Commands

Frontend:

```powershell
cd frontend
cmd /c npm install
cmd /c npm run build
cmd /c npm run dev
```

Docker:

```powershell
docker compose up --build -d
docker compose ps
docker compose logs --tail=100 api-gateway
docker compose logs --tail=100 product-service
docker compose logs --tail=100 payment-service
docker compose restart frontend
```

Build selected services:

```powershell
docker compose build api-gateway frontend
docker compose build user-service product-service inventory-service order-service payment-service
```

## Main Pages

```text
/                         Public marketplace before login
/login                    Public marketplace with login form
/register                 Public marketplace with register form
/dashboard                Role-based dashboard redirect
/dashboard/admin          Admin console
/dashboard/seller         Seller workspace
/dashboard/buyer          Buyer marketplace and cart
```

## API Routes

### User Service

```http
POST /api/users/register
POST /api/users/login
GET  /api/users/me
GET  /api/users
```

### Product Service

```http
GET  /api/products
GET  /api/products/mine
POST /api/products
POST /api/products/{id}/images
```

### Inventory Service

```http
GET  /api/inventory/{productId}
POST /api/inventory
POST /api/inventory/reserve
```

### Order Service

```http
POST /api/orders
GET  /api/orders/mine
GET  /api/orders
```

### Payment Service

```http
GET  /api/payments
POST /api/payments/checkout
POST /api/payments/webhook
```

## Stripe Setup

Stripe is used for buyer checkout.

1. Add your test secret key to `.env`.
2. Start the stack.
3. Forward webhooks with the Stripe CLI:

```powershell
stripe listen --forward-to localhost:8080/api/payments/webhook
```

4. Copy the generated `whsec_...` value into:

```env
STRIPE_WEBHOOK_SECRET=whsec_your_value_here
```

5. Restart the payment service:

```powershell
docker compose up -d payment-service
```

Payment events handled:

```text
checkout.session.completed
checkout.session.expired
checkout.session.async_payment_failed
```

## Fresh Start

To clear local Docker data and start from clean databases:

```powershell
docker compose down -v
docker compose up --build
```

This removes Docker volumes for PostgreSQL, MongoDB, and MinIO, so uploaded images and saved data will be deleted.

## Verification

Before handing off or pushing changes, verify:

```powershell
cd frontend
cmd /c npm run build
```

Then verify Docker builds:

```powershell
docker compose build
```

Then start the system:

```powershell
docker compose up -d
docker compose ps
```

Expected result:

- Frontend TypeScript build passes.
- Spring Boot service images build successfully.
- API Gateway starts on `8080`.
- Frontend starts on `5173`.
- Public marketplace shows product images and prices before login.
- Seller can create products and upload images.
- Buyer can checkout through Stripe when Stripe keys are configured.
- Stripe webhook updates payment and order status.

## Senior Engineering Signals

- Microservices separated by business capability.
- API Gateway protects private routes and relays identity.
- Public catalog route supports anonymous product discovery.
- Each service owns its data boundary.
- Kafka decouples product, inventory, order, and payment workflows.
- PostgreSQL is used for transactional data.
- MongoDB is used for flexible catalog documents.
- MinIO handles binary object storage.
- Stripe Checkout avoids collecting card details directly.
- Webhooks drive authoritative payment state.
- TypeScript frontend uses typed domain models and reusable components.
- Docker Compose reproduces the complete local environment.

## Notes

- This is a portfolio-grade local development system, not a hardened production deployment.
- Real production deployments should add observability, centralized secrets, TLS, CI/CD, persistent volumes, Kubernetes manifests, request tracing, stronger rate limits, and production-grade Kafka/PostgreSQL/MongoDB configurations.
- Stripe images must be public HTTPS URLs to render inside Stripe Checkout. Local MinIO URLs are intentionally not passed as Stripe product images.

