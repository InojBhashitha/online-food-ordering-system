# Online Food Ordering and Delivery System

NIBM Object-Oriented Programming (OOP) Coursework — Standalone JavaFX Application styled with **AtlantaFX**.

## Architecture & Separation of Concerns

Domain models and business logic are strictly separated from the JavaFX UI layer:

- `com.foodorder.user.model` — **Pure OOP Domain Models (Zero UI imports)**
  - `abstract class User`: Private fields, input validation, private SHA-256 password hashing, and abstract `getRoleName()`, `getDashboardView()`, and `getPermissions()`
  - `Customer extends User`, `Admin extends User`, `DeliveryRider extends User`: Override `getDashboardView()` and `getPermissions()` per role
- `com.foodorder.user.service` — **Business Logic & Persistence (Zero UI imports)**
  - `UserService`: Overloaded `login(String email, String password)` vs `login(String phone, int otp)` and full User CRUD persisted to `data/users.csv`
- `com.foodorder.user.ui` — **Clean JavaFX + AtlantaFX UI Layer**
  - `ThemeManager`: Live theme switcher (`Primer Light`, `Primer Dark`, `Cupertino Light`, `Cupertino Dark`, `Nord`, `Dracula`)
  - `AuthView`: Segmented pill login (`Email`, `Phone + OTP`, `Create Account`) + quick demo login bar
  - `RoleDashboardFactory`: Maps `user.getDashboardView()` to role-specific AtlantaFX cards & tiles
  - `MainLayoutView`: Sidebar workspace, Role & Permissions tiles, Profile settings + Danger Zone, and Admin CRUD `TableView`
- `com.foodorder.menu` — **Member 2: Menu & Food Catalog (Implemented)**
  - `model` (Zero UI imports): `abstract class MenuItem` (private `basePrice > 0` and `stock >= 0` validation) extended by `FoodItem`, `BeverageItem` (+8% tax), and `ComboMeal` (-% combo discount), each overriding `calculateFinalPrice()`
  - `service` (Zero UI imports): `MenuService` with overloaded `searchMenu(String name)` vs `searchMenu(String category, double maxPrice)`, category filtering, and full CRUD persisted to `data/menu.csv`
  - `ui`: `MenuCatalogView` with AtlantaFX menu cards, dual overloaded search modes, category chips, and Admin Menu CRUD `TableView`
- `com.foodorder.order` — **Member 3: Order & Payment Engine (Implemented)**
  - `model` (Zero UI imports): `interface Payable` implemented by `CardPayment` (16-digit card/CVV validation) and `CashOnDelivery` (+LKR 100 COD service fee), `OrderItem`, and `Order` (Composition: `Order` *has-a* `List<OrderItem>`, overloaded `calculateTotal()` vs `calculateTotal(String promoCode)`, and private encapsulated status transitions)
  - `service` (Zero UI imports): `OrderService` with stock verification/deduction, order creation, history lookup, status updates, and cancellation with stock restore (`data/orders.csv`)
  - `ui`: `OrderView` with AtlantaFX cart builder, live promo total preview, Card/COD payment switcher, customer order history, and Admin order CRUD table
- `com.foodorder.delivery` — **Member 4: Delivery & Dispatch (Implemented)**
  - `model` (Zero UI imports): `abstract class DeliveryMethod` extended by `StandardDelivery` and `ExpressDelivery` (overriding `calculateDeliveryFee(double distance)` and `estimateTime()`), and `DeliveryAssignment` (linking `Order` + `DeliveryRider` with private status locks preventing `DELIVERED` before `PICKED_UP`)
  - `service` (Zero UI imports): `DeliveryService` with overloaded `assignRider(String orderId)` vs `assignRider(String orderId, String zone)`, Order status sync (`OUT_FOR_DELIVERY` / `COMPLETED`), and full Delivery CRUD persisted to `data/deliveries.csv`
  - `ui`: `DeliveryView` providing AtlantaFX Admin Dispatch Center, Rider Assigned Deliveries Queue, and Customer 3-Stage Live Tracking

## How to Run

```bash
mvn compile exec:java
```
*(or `mvn javafx:run`)*

## Default Demo Accounts

| Role | Email | Password | Phone |
|------|-------|----------|-------|
| Admin | `admin@food.com` | `admin123` | `0771111111` |
| Customer | `inoj@food.com` | `pass123` | `0772222222` |
| Delivery Rider | `rider@food.com` | `rider123` | `0773333333` |
