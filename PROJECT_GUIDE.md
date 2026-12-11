# Project Guide — Architecture, File Flow & Full-Stack Interview Reference

---

## 1. Why Recent Architecture Upgrades Were Made

| Question | Answer in This Codebase |
| --- | --- |
| **Why was a Public Page missing earlier, and why is it here now?** | Previously the app launched directly into a single-tenant stock table. Now that customers belong to different organizations and verticals (SIM, School, Banking, Construction), `/` serves [`PublicHomePage.jsx`](frontend/src/pages/PublicHomePage.jsx) powered by [`PublicController.java`](backend/inventory-service/src/main/java/com/inventory/controller/PublicController.java) (`/api/v1/public/overview`) so visitors can explore supported verticals and metrics before signing in or registering. |
| **Why use `config.js` instead of hardcoded `localhost` URLs?** | [`config.js`](frontend/src/config/config.js) reads runtime `window.__APP_CONFIG__` or Vite's `VITE_API_BASE_URL` (default `/api/v1`). Changing environments (dev proxy, staging, production API domain) requires zero code edits. |
| **Why use a common `ApiResponse<T>` envelope everywhere?** | Every endpoint returns `{ success, statusCode, status, message, data, timestamp }` via [`ApiResponse.java`](backend/inventory-service/src/main/java/com/inventory/dto/ApiResponse.java) and [`GlobalExceptionHandler.java`](backend/inventory-service/src/main/java/com/inventory/exception/GlobalExceptionHandler.java), so [`httpClient.js`](frontend/src/services/httpClient.js) handles success unwrapping and error parsing in one place. |
| **Why use one modular service instead of 5 separate microservices for SIM/School/Banking/Construction?** | All 5 verticals share identical inventory math (pricing, stock deltas, low-stock alerts, audit movements), differing only in metadata (`InventoryType` code prefix, unit label, suggested categories). A **Modular Monolith** with domain-focused services avoids duplicating 5 databases/deployments while keeping each tenant strictly isolated by `owner_id`. |
| **How was the CORS `403` error solved?** | [`SecurityConfig.java`](backend/inventory-service/src/main/java/com/inventory/security/SecurityConfig.java) enables `.cors(Customizer.withDefaults())`, permits `HttpMethod.OPTIONS` preflight requests before JWT checks, and configures `allowedOriginPatterns` (`http://localhost:*`, `http://127.0.0.1:*`) with `Authorization` headers allowed. |

---

## 2. Backend Folder & File Flow (`backend/inventory-service/src/main/java/com/inventory/`)

Request lifecycle: `HTTP Request` -> `JwtAuthenticationFilter` -> `SecurityConfig` -> `Thin Controller` -> `Service (@Transactional)` -> `Repository (JPA)` -> `PostgreSQL`.

| Folder / File | What Logic Lives Here & Why |
| --- | --- |
| `InventoryApplicationMain.java` | Spring Boot entry point + startup `log.info`. |
| `model/Role.java`, `InventoryType.java` | `Role` (`CUSTOMER`, `ADMIN`) and `InventoryType` enum storing each vertical's display name, SKU/code prefix, unit label, and suggested categories. |
| `model/UserAccount.java` | `users` entity storing normalized email, BCrypt `passwordHash`, `organizationName`, `role`, and chosen `inventoryType`. |
| `model/Product.java` | `products` entity scoped by `(owner_id, product_code)` unique constraint, `BigDecimal` pricing (`HALF_UP`), `Math.addExact` overflow guard, `@Version` optimistic locking. |
| `model/StockMovement.java`, `MovementType.java` | Immutable audit ledger (`INITIAL`, `RESTOCK`, `SALE`) recording every quantity delta and resulting balance. |
| `dto/*` (`record`s) | Immutable API contracts (`ApiResponse<T>`, `RegisterRequest`, `LoginRequest`, `AuthResponse`, `CreateProductRequest`, `UpdateProductRequest`, `StockAdjustmentRequest`, `ProductResponse`, `StockMovementResponse`, `InventorySummaryResponse`, `PublicOverviewResponse`). |
| `repository/*` | `UserAccountRepository`, `ProductRepository` (owner-scoped & admin-filtered `JOIN FETCH` queries), `StockMovementRepository`. |
| `security/JwtService.java` | Signs and verifies HMAC-SHA256 JWT tokens (`jjwt` 0.12.6) carrying `email`, `userId`, `role`, and `inventoryType`. |
| `security/JwtAuthenticationFilter.java` | Runs once per request, extracts `Authorization: Bearer <token>`, loads `UserAccount`, and populates `SecurityContextHolder`. |
| `security/SecurityConfig.java` | Stateless filter chain: opens `/api/v1/auth/login`, `/api/v1/auth/register`, `/api/v1/public/**`; restricts `/api/v1/admin/**` to `ADMIN`; requires JWT on `/api/v1/products/**`; configures CORS + `BCryptPasswordEncoder`. |
| `service/EmailNotificationService.java` | Sends live welcome/account summary emails via `JavaMailSender` when `MAIL_ENABLED=true` & SMTP credentials exist; otherwise logs safely without crashing signup. |
| `service/AuthService.java` | Handles signup (duplicate email check, BCrypt hash, email trigger, JWT issue) and login verification. |
| `service/ProductService.java` | Dynamic owner-scoped CRUD, `sell`/`restock` via shared `applyStockMovement(...)` helper, summary KPIs, low-stock warnings (`log.warn`). |
| `service/AdminService.java` | Cross-tenant read queries for Admins: all registered organizations, all customer products, and all stock movements filtered by customer or vertical. |
| `service/PublicShowcaseService.java` | Aggregates non-sensitive counts and vertical metadata for the unauthenticated landing page. |
| `controller/*` | Thin HTTP adapters (`PublicController`, `AuthController`, `ProductController`, `AdminController`): only route binding, `@Valid`, `@AuthenticationPrincipal`, and `ApiResponse<T>` wrapping. |
| `exception/GlobalExceptionHandler.java` | Translates `ProductNotFoundException` (`404`), `InvalidCredentialsException` (`401`), `AccessDeniedException` (`403`), duplicates/stock/lock conflicts (`409`), and validation errors (`400`) into `ApiResponse.error(...)`. |
| `config/InventorySeeder.java` | Seeds 1 Admin and 4 sample vertical Customer accounts (`!test` profile) when `users` is empty. |

---

## 3. Frontend Folder & File Flow (`frontend/src/`)

Execution flow: `index.html` -> `main.jsx` -> `App.jsx` (`BrowserRouter` + `AuthProvider`) -> `ProtectedRoute` -> `Page` -> `Service` -> `httpClient.js` (`config.js`) -> `Backend API`.

| Folder / File | What Logic Lives Here & Why |
| --- | --- |
| `main.jsx` | Mounts React `App` inside `StrictMode` and loads `styles/tokens.css` + `styles/app.css`. |
| `config/config.js` | Single source of truth for `apiBaseUrl` (`VITE_API_BASE_URL` / runtime config), storage keys, route endpoints, and vertical metadata (`getVerticalMeta`). |
| `services/httpClient.js` | Wraps `fetch`: prepends `APP_CONFIG.apiBaseUrl`, attaches `Authorization: Bearer <token>`, dispatches `app:service-unavailable` if the backend is down (`502`/`503`/`504`/network error), unwraps `ApiResponse.data`, and normalizes `fieldErrors`. |
| `services/authService.js`, `inventoryService.js`, `adminService.js`, `publicService.js` | Feature-specific API clients calling `apiRequest(...)` with paths from `config.js`—components never touch raw URLs. |
| `context/AuthContext.jsx` | Holds `user`, `token`, `isAuthenticated`, `isAdmin`, `login`, `register`, `logout` in React Context + `localStorage`, and enforces a **2-minute inactivity auto-logout** (`APP_CONFIG.inactivityTimeoutMs`) across mouse, keyboard, click, scroll, and touch events. |
| `routes/ProtectedRoute.jsx` | Guards `/dashboard` (`CUSTOMER`) and `/admin` (`ADMIN`), redirecting guests to `/login` and mismatched roles to their own workspace. |
| `pages/PublicHomePage.jsx` | Public showcase at `/`: displays live organization/unit totals and vertical cards linking straight to `/register?vertical=...`. |
| `pages/LoginPage.jsx` | Sign-in form + quick-fill demo account buttons; redirects by role (`ADMIN` -> `/admin`, `CUSTOMER` -> `/dashboard`). |
| `pages/RegisterPage.jsx` | Signup form where customers pick their **Inventory Service Vertical** and see live email delivery status. |
| `pages/DashboardPage.jsx` | Customer workspace: shows organization/vertical banner, KPI cards, search/category/low-stock filters, CRUD modals, and movement ledger. |
| `pages/AdminPage.jsx` | Admin-only console: lists all registered organizations, lets Admin filter all customers' uploaded/updated products and movements by customer or vertical. |
| `pages/MaintenancePage.jsx` | Friendly fallback page rendered automatically whenever the backend service is unreachable or returning `502`/`503`/`504`, with a **Retry Connection** health check button. |
| `components/*` | Reusable UI building blocks: `Navbar` (sticky role-aware header), `Footer` (sticky bottom footer with `@Sri hruday preetham perika 2027` copyright and quick links), `Modal` (shared `Escape` handler), `SummaryCards` (color-coded KPI cards), `FilterBar`, `ProductTable` (supports `showOwner` & `readOnly` for Admin), `ProductModal` (vertical-aware `<datalist>` categories), `StockActionModal`, `MovementFeed`. |
| `styles/tokens.css`, `styles/app.css` | Multi-accent color palette (indigo, emerald, teal, amber, rose, violet) with high-contrast gradients for the header, public hero, vertical cards, KPI cards, and sticky footer, plus `prefers-reduced-motion` support. |
| `utils/formatters.js` | Pure formatting helpers (`Intl.NumberFormat` currency, dates, stock status badges). |

---

## 4. Why We Chose Each Frontend Tool (Simple Comparison & Alternatives)

| Tool in This Project | Common Alternatives | Why We Use It Here (In Simple Terms) |
| --- | --- | --- |
| **Vite** (`vite`, `vite.config.js`) | Create React App (CRA — deprecated), Webpack, Next.js | **Instant startup & fast edits.** Old Webpack/CRA rebuilds the whole bundle before opening the browser; Vite serves files natively over ES modules in milliseconds, refreshes only the edited component (HMR), and gives us a built-in `/api` proxy to `:8790` without needing a separate server. *(Next.js is great for SSR/SEO blogs, whereas a role-based SPA dashboard works cleanly with Vite + Spring Boot.)* |
| **ESLint + `eslint-plugin-sonarjs` + `react-hooks`** (`eslint.config.js`) | No linter, Prettier only, TSLint (deprecated) | **Catches bugs & messy code before running the app.** Prettier only fixes spacing/quotes; ESLint + SonarJS warns on unused variables, broken `useEffect` dependency arrays, cognitive complexity, and nested ternaries (`sonarjs/no-nested-conditional`), keeping code clean like SonarQube does for Java. |
| **Vitest** (`vitest`) | Jest, Mocha | **Zero-config fast unit test runner built for Vite.** Jest needs extra Babel/ESM setup to understand Vite JSX imports; Vitest reuses `vite.config.js` directly, supports `vi.mock()` for stubbing API services, and runs all tests in ~1–2 seconds. |
| **React Testing Library + `user-event` + `jsdom`** | Enzyme (deprecated), Cypress/Playwright (E2E) | **Tests UI the way a real user uses it.** Instead of checking internal React state, we render components in `jsdom` (a lightweight simulated browser in Node) and assert what's visible on screen (`getByRole`, `getByLabelText`, `user.click`, `user.type`). *(Playwright/Cypress are added later when testing full browser + live backend E2E.)* |
| **React Router (`react-router-dom`)** | `if/else` state switching, Next.js App Router | **Real bookmarkable URLs in a Single-Page App.** Lets `/`, `/login`, `/register`, `/dashboard`, and `/admin` work with browser Back/Forward buttons and `<ProtectedRoute>` role checks without full-page reloads. |
| **`lucide-react` + CSS Tokens (`tokens.css`)** | Material UI, Bootstrap, raw inline hex colors | **Lightweight, clean, zero-bloat styling.** Tree-shakes only the crisp SVG icons we import (smaller bundle) and keeps every theme color in one file (`tokens.css`) so the whole app updates consistently. |

---

## 5. Full-Stack Interview Guide: Frontend Concepts Mapped to Spring Boot

| React / Frontend Concept | Spring Boot Equivalent | Simple Real-World Example |
| --- | --- | --- |
| **`config.js` + `.env`** | `application.properties` + `@Value` | Just like you don't hardcode Postgres passwords in `ProductService.java`, you don't hardcode `http://localhost:8790` in JSX—both read environment config at startup. |
| **Virtual DOM & Reconciliation** | Diffing / Dirty Checking (Hibernate) | Instead of rebuilding the entire browser webpage on every keystroke, React compares a lightweight in-memory tree and updates only the single table cell or badge that changed (like Hibernate updating only modified columns). |
| **`props` vs `state` (`useState`)** | Method Parameters vs Entity Fields | `props` are read-only inputs passed from parent (`DashboardPage` -> `ProductTable`), like arguments passed to a Java method. `state` (`useState`) is private mutable memory inside a component that triggers a UI re-render when updated. |
| **Controlled Form Inputs** | `@RequestBody` + `@Valid` DTO binding | An `<input value={amount} onChange={...}>` keeps React state in sync with every keystroke so `StockActionModal` can preview `Current stock -> New stock` live before submitting. |
| **`useEffect`** | `@PostConstruct` / Lifecycle Listeners | Runs side effects after render (fetching `/api/v1/products` when filters change, starting a toast timer, or registering an `Escape` key listener) and returns a cleanup function (`clearTimeout`, `removeEventListener`) to prevent memory leaks. |
| **`useCallback` / `useMemo`** | Caching / Stable Bean References | `useCallback` preserves function identity across re-renders so `useEffect([loadDashboard])` doesn't loop infinitely; `useMemo` caches derived objects like `AuthContext`'s value object. |
| **`AuthContext` + `ProtectedRoute`** | `SecurityContextHolder` + `SecurityFilterChain` | Backend checks `JwtAuthenticationFilter` + `@PreAuthorize("hasRole('ADMIN')")` before running `AdminController`. Frontend mirrors this UX with `AuthContext` + `<ProtectedRoute requiredRole="ADMIN">` so unauthorized users never see Admin screens (though backend always enforces real security). |
| **Client-Side Routing (`BrowserRouter`)** | `@RequestMapping` DispatcherServlet | Instead of requesting a brand-new HTML page from the server on every click, React Router swaps `<PublicHomePage />`, `<DashboardPage />`, or `<AdminPage />` instantly in the browser while updating the URL. |
| **`httpClient.js` + `Promise.all`** | `RestTemplate`/`WebClient` + Parallel Futures | `Promise.all([listProducts(), getSummary(), ...])` fires independent API calls concurrently—just like `CompletableFuture.allOf`—cutting dashboard load time. |
| **CORS Preflight (`OPTIONS` / `403`)** | `CorsConfigurationSource` in `SecurityConfig` | Browsers block `localhost:8791` from calling `localhost:8790` unless the server explicitly answers the `OPTIONS` preflight with matching `Access-Control-Allow-Origin` and `Authorization` headers. |
