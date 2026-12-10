# Online Food Ordering and Delivery System

NIBM Object-Oriented Programming (OOP) Coursework — Standalone Java Swing Application.

## Project Structure (4-Member Modular Design)

- `com.foodorder.user` — **Member 1: User & Role Management** (Implemented)
  - **Abstraction & Inheritance**: `abstract class User` extended by `Customer`, `Admin`, and `DeliveryRider`
  - **Polymorphism (Method Overriding)**: `getDashboardView()` and `getPermissions()` overridden per role
  - **Polymorphism (Method Overloading)**: `login(String email, String password)` vs `login(String phone, int otp)` in `UserService`
  - **Encapsulation & CRUD**: Private fields with validation & SHA-256 password hashing in `User`; full Registration, Role/Permission View, Profile Update, and Account Delete persisted to `data/users.csv`
- `com.foodorder.menu` — **Member 2: Menu & Food Catalog** (Package ready)
- `com.foodorder.order` — **Member 3: Order & Payment Engine** (Package ready)
- `com.foodorder.delivery` — **Member 4: Delivery & Dispatch** (Package ready)

## How to Run

### Using Maven
```bash
mvn compile exec:java
```

### Using plain `javac` / `java`
```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out com.foodorder.Main
```

## Default Demo Accounts

| Role | Email | Password | Phone |
|------|-------|----------|-------|
| Admin | `admin@food.com` | `admin123` | `0771111111` |
| Customer | `inoj@food.com` | `pass123` | `0772222222` |
| Delivery Rider | `rider@food.com` | `rider123` | `0773333333` |
