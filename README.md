# MicroMart - E-Commerce Platform with Microtransactions

A full-stack e-commerce platform supporting both traditional product purchases and microtransactions (small payments under $5 for digital items, tips, premium features, and in-app credits).

## Tech Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Backend      | Spring Boot 3.2, Java 17, Spring Security, JPA, WebSocket |
| Frontend     | Next.js 14, React, TypeScript, Tailwind CSS, Zustand |
| Database     | PostgreSQL (Flyway migrations)      |
| Cache        | Redis (with caching layer)          |
| Payments     | Stripe                              |
| Auth         | JWT (Spring Security)               |
| Documentation| Swagger/OpenAPI (springdoc)         |
| Testing      | JUnit 5, Mockito                    |
| Email        | Thymeleaf + JavaMail (Resend/SendGrid) |
| Deployment   | Docker, GitHub Actions, GHCR         |
| UI Docs      | Storybook                           |

## Features - All Phases Complete

### Phase 1: MVP
- User registration & login (JWT authentication)
- Product browsing (categories, search, filters, pagination)
- Product detail pages
- Shopping cart (persistent per user)
- Checkout with Stripe Payment Intents
- Order history & tracking
- Admin dashboard (product CRUD, order management)

### Phase 2: Microtransactions & Engagement
- Wallet system (top-up with Stripe)
- Spend from wallet balance during checkout
- Transaction history ledger
- Reviews & ratings with verified purchase badges
- Wishlist & favorites
- Coupon codes & discounts (percentage + fixed)
- Direct microtransactions (instant digital purchases)
- Creator tipping system
- Premium feature unlocking

### Phase 3: Advanced Features
- Email notifications (order confirmation, shipping) - Thymeleaf HTML templates
- Real-time order tracking - Spring WebSocket + STOMP
- Product recommendations - "Users also bought" collaborative filtering
- Personalized recommendations - Based on user purchase history
- Multi-currency support - Currency conversion with exchange rates
- Seller accounts (marketplace mode) - Storefronts, verified sellers
- PWA support - Installable web app with manifest
- Real-time notification bell - Live order status updates
- Order tracking timeline - Visual progress indicator
- User profile management - Edit profile, quick links

## Project Structure

```
E-app/
├── backend/                    # Spring Boot Backend
│   ├── src/main/java/com/micromart/
│   │   ├── config/             # Security, Stripe, WebSocket, CORS, OpenAPI, Cache
│   │   ├── controller/         # REST API endpoints
│   │   │   └── admin/          # Admin-only endpoints
│   │   ├── dto/                # Request/Response DTOs
│   │   ├── entity/             # JPA entities (15 tables, indexed)
│   │   ├── exception/          # Custom exceptions
│   │   ├── repository/         # Spring Data JPA repos
│   │   ├── security/           # JWT filter & token provider
│   │   └── service/            # Business logic (with caching)
│   ├── src/main/resources/
│   │   ├── application.properties  # Now uses env vars
│   │   ├── db/migration/       # Flyway migration scripts
│   │   └── templates/          # Email HTML templates
│   ├── src/test/java/com/micromart/service/  # Unit tests
│   └── Dockerfile             # Multi-stage build with healthcheck
├── frontend/                   # Next.js Frontend
│   ├── src/
│   │   ├── app/                # Next.js App Router pages
│   │   │   ├── (auth)/         # Login & Register
│   │   │   ├── products/       # Product browsing + detail
│   │   │   ├── cart/           # Shopping cart
│   │   │   ├── checkout/       # Checkout with coupons
│   │   │   ├── orders/         # Order history + tracking
│   │   │   ├── wallet/         # Wallet & transactions
│   │   │   ├── wishlist/       # Saved items
│   │   │   ├── profile/        # User profile
│   │   │   ├── admin/          # Admin dashboard + CRUD
│   │   │   ├── store/          # Seller storefronts
│   │   │   └── become-seller/  # Seller registration
│   │   ├── components/         # Navbar, Reviews, Recommendations
│   │   ├── hooks/              # WebSocket hook
│   │   ├── lib/                # API client, error handling
│   │   ├── store/              # Zustand stores (with error handling)
│   │   └── types/              # TypeScript types
│   ├── .storybook/             # Storybook configuration
│   ├── public/manifest.json    # PWA manifest
│   └── Dockerfile              # Multi-stage build with healthcheck
├── docker-compose.yml          # Dev (PostgreSQL + Redis)
├── docker-compose.prod.yml     # Production (full stack with healthchecks)
├── .env.example                # Backend environment template
├── .github/workflows/ci.yml    # CI/CD pipeline (build, test, deploy)
└── README.md
```

## Getting Started

### Prerequisites
- Java 17+
- Node.js 20+
- Docker & Docker Compose
- Maven

### Option 1: Docker (Recommended)

```bash
# Copy environment files
cp .env.example .env
cp frontend/.env.example frontend/.env.local

# Update .env with your secrets (JWT_SECRET, STRIPE_API_KEY, etc.)

# Start everything
docker-compose -f docker-compose.prod.yml up --build

# Backend: http://localhost:8080
# Frontend: http://localhost:3000
# Swagger UI: http://localhost:8080/swagger-ui.html
# Health check: http://localhost:8080/actuator/health
```

### Option 2: Manual Setup

#### 1. Start Infrastructure
```bash
docker-compose up -d postgres redis
```

#### 2. Backend
```bash
cd backend

# Copy and configure environment
cp .env.example .env
# Edit .env with your values

# Run with Maven
mvn spring-boot:run

# Or run tests
mvn clean verify
```

#### 3. Frontend
```bash
cd frontend

npm install
cp .env.example .env.local

# Update .env.local with your Stripe test publishable key
npm run dev

# Run Storybook (UI component docs)
npm run storybook
```

## Environment Variables

### Backend (`.env`)
```
JWT_SECRET=your_256bit_secret_key_here
STRIPE_API_KEY=sk_test_your_stripe_secret_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret
SPRING_DATASOURCE_PASSWORD=your_db_password
SPRING_MAIL_PASSWORD=your_resend_api_key
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
```

### Frontend (`frontend/.env.local`)
```
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY=pk_test_your_key
NEXT_PUBLIC_WS_URL=http://localhost:8080/ws
```

## Default Accounts

| Email | Password | Role |
|-------|----------|------|
| admin@micromart.com | admin123 | Admin |
| user@micromart.com | user123 | User ($25 wallet) |
| seller@micromart.com | seller123 | Seller (TechHub store) |

## API Endpoints

### Public
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | User registration |
| POST | /api/auth/login | User login |
| GET | /api/products | List products (cached) |
| GET | /api/products/{id} | Get product detail (cached) |
| GET | /api/products/search | Search products |
| GET | /api/products/category/{id} | Products by category (cached) |
| GET | /api/categories | List categories (cached) |
| GET | /api/reviews/product/{id} | Get product reviews |
| GET | /api/currency | List currencies |
| GET | /api/currency/convert | Convert currency |
| GET | /api/sellers | Verified sellers |
| POST | /api/coupons/validate | Validate coupon |

### Authenticated
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/cart | Get cart |
| POST | /api/cart/items | Add to cart |
| PUT | /api/cart/items/{id} | Update quantity |
| DELETE | /api/cart/items/{id} | Remove from cart |
| POST | /api/orders/checkout | Checkout |
| GET | /api/orders | Order history |
| GET | /api/wallet/balance | Wallet balance |
| POST | /api/wallet/topup | Top up wallet |
| GET | /api/wallet/transactions | Transaction history |
| POST | /api/reviews | Create review |
| PUT | /api/reviews/{id} | Update review |
| DELETE | /api/reviews/{id} | Delete review |
| GET | /api/wishlist | Get wishlist |
| POST | /api/wishlist/{productId} | Add to wishlist |
| DELETE | /api/wishlist/{productId} | Remove from wishlist |
| POST | /api/micro/purchase | Instant wallet purchase |
| POST | /api/micro/tip | Tip a creator |
| POST | /api/micro/unlock | Unlock premium feature |
| POST | /api/sellers | Create seller profile |
| GET | /api/sellers/me | My seller profile |

### Admin Only
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/admin/products | Create product |
| PUT | /api/admin/products/{id} | Update product |
| DELETE | /api/admin/products/{id} | Delete product |
| GET | /api/admin/orders | List all orders |
| PUT | /api/admin/orders/{id}/status | Update order status |
| POST | /api/admin/coupons | Create coupon |
| PUT | /api/admin/coupons/{id} | Update coupon |
| PUT | /api/admin/coupons/{id}/toggle | Toggle coupon |

### WebSocket
| Endpoint | Description |
|----------|-------------|
| /ws | STOMP WebSocket for real-time notifications |

## API Documentation

Swagger UI is available at: `http://localhost:8080/swagger-ui.html`
API docs (OpenAPI JSON): `http://localhost:8080/api-docs`

## Database Migrations (Flyway)

Database schema is managed via Flyway migrations:
```
backend/src/main/resources/db/migration/
└── V1__initial_schema.sql
```

To reset the database:
```bash
# Drop and recreate the database, then run the app to apply migrations
```

## Caching Strategy

Redis caching is implemented for frequently accessed data:
- **Products**: 5 minutes TTL
- **Categories**: 30 minutes TTL
- Cache is evicted on product create/update/delete

## Testing

```bash
cd backend
mvn clean verify  # Runs all tests

# Test classes:
# - ProductServiceTest
# - OrderServiceTest
# - AuthServiceTest
# - CartServiceTest
```

## Sample Coupon Codes

| Code | Discount | Conditions |
|------|----------|------------|
| WELCOME10 | 10% off | Min $5 order, max $10 discount |
| SAVE5 | $5 off | Min $10 order |
| MICRO25 | 25% off | Min $20 order, max $20 discount |
| FREESHIP | Up to $5 off | No minimum |

## Database Schema

```
Users (id, email, password, role, wallet_balance) + indexes
Products (id, name, description, price, stock, category_id, seller_id, images[], is_digital) + indexes
Categories (id, name, slug, description)
Orders (id, user_id, total, status, order_type, stripe_payment_intent_id) + indexes
OrderItems (id, order_id, product_id, quantity, price)
Cart (id, user_id, created_at, updated_at)
CartItems (id, cart_id, product_id, quantity)
Transactions (id, user_id, type, amount, description, stripe_payment_id) + indexes
WalletTopUps (id, user_id, amount, stripe_payment_id, status)
Reviews (id, user_id, product_id, rating, comment, verified_purchase, created_at) + indexes
Wishlists (id, user_id, product_id, created_at) + indexes
Coupons (id, code, discount_value, discount_type, min_order, max_discount, usage_limit, usage_count, active, valid_from, valid_until)
CouponCategories (coupon_id, category_id)
Sellers (id, user_id, store_name, description, logo_url, verified, commission_rate, total_earnings, total_sales)
CurrencyRates (id, currency_code, currency_name, currency_symbol, rate_to_usd, active, last_updated)
OrderNotifications (id, order_id, user_id, message, type, is_read, created_at) + indexes
```

## Microtransaction Strategy

### Wallet System (Recommended)
Users top up their wallet ($10+) via Stripe once, then make microtransactions from their balance. This avoids Stripe fees on each small purchase.

**Example flow:**
1. User tops up $10 (Stripe fee applied once: ~$0.59)
2. User buys 40 items at $0.25 each from wallet balance (no Stripe fees)
3. All transactions tracked in database ledger

### Stripe Integration
- Payment Intents API for secure card payments
- Webhook handling for async payment events
- Test mode keys for development

## Deployment

### Container Registry (GHCR)
Images are automatically pushed to GitHub Container Registry on merge to main:
```bash
# Pull images
docker pull ghcr.io/your-org/E-app/micromart-backend:latest
docker pull ghcr.io/your-org/E-app/micromart-frontend:latest
```

### Full Stack (Docker)
```bash
docker-compose -f docker-compose.prod.yml up -d
```

Health checks are configured for all services:
- Backend: `http://localhost:8080/actuator/health`
- Frontend: `http://localhost:3000/api/health`

## CI/CD

GitHub Actions workflow (`.github/workflows/ci.yml`):
1. Run backend tests (JUnit + Mockito) on every PR
2. Run frontend lint + build on every PR
3. Build Docker images on main branch merge
4. Push images to GitHub Container Registry (GHCR)
5. Deploy notification hook ready for Railway/Render/Vercel

## UI Component Documentation

Storybook is available for developing and documenting UI components:
```bash
cd frontend
npm run storybook  # Runs at http://localhost:6006
```

## Error Handling

Frontend uses a centralized error handling system (`src/lib/errorHandler.ts`):
- `ApiError` class with status codes
- `parseError()` for consistent error parsing
- Zustand stores include `error` state for user feedback

## License

MIT
