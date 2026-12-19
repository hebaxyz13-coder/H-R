# Tasty Corner – Restaurant Ordering System

**Platform:** Java 17+, Java Swing, Maven (`pom.xml`), IntelliJ IDEA (`Tasty_Corner.iml`)  
**Languages:** Bilingual **English (LTR)** & **Arabic (RTL)** with instant live switcher  
**Offline Ready:** All 8 food photographs, brand logo, and interactive delivery map run **100% offline** with zero external libraries.

## Color Theme
- Background Light Blue: `#E8F4FC`
- Primary Sky Blue: `#0284C7` (Dark: `#0369A1`)
- Warm Orange Accent: `#F97316` (Dark: `#EA580C`)
- Diet / Healthy Accent: `#059669`

## Key Features
1. **8-Step Guided Order Journey:**
   `Welcome → Home → Menu → Product Details → Cart → Customer Details → Order Summary → Confirmation`
2. **Instant Bilingual Switch (EN / العربية):** Click the language button in the top navigation bar at any step to switch all screens, labels, dish names, ingredients, errors, dialogs, and layout direction (**LTR ↔ RTL**) without losing data.
3. **Demo Payment Methods (`Visa`, `Mastercard`, `Cash`, `E-Wallet`):**
   - Selecting **Visa** or **Mastercard** reveals an inline card entry form (`Cardholder Name`, `Card Number`, `Expiry Date MM/YY`, `CVV`) with `Save Card` and `Cancel`.
   - Validates cardholder name, 16-digit card number, brand prefix hint (`4` for Visa, `5`/`2` for Mastercard), future `MM/YY`, and 3-digit `CVV`.
   - **Privacy & Security:** Full card numbers and CVV are cleared immediately and **never stored** — only masked metadata (`Visa •••• •••• •••• 4242`) is displayed. Demo mode only; no real financial transactions occur.
4. **Interactive Delivery Location Map (`DeliveryMapDialog`):**
   - Pure Java 2D Swing interactive street map — click or drag the orange **Pin** to select a delivery location.
   - Automatically fills the nearest neighborhood, street, and approximate coordinates (`lat, lon`).
   - Editable **manual address fallback** and explicit **`Confirm Location`** button shown clearly before checkout.
5. **Menu Search, Categories & Diet/Nutrition Clarity:**
   - Filter by category, search in English or Arabic, or toggle **Diet / Low-Cal Only**.
   - Displays calories, protein, carbs, prep time, and diet-friendly badges on cards and details.
6. **Order Summary, Final Confirmation Dialog & Quick Reorder:**
   - Clear summary of items, quantities, prices, promo discount, 5% tax, delivery fee, confirmed map location, and masked payment method.
   - Quick `Edit Cart` and `Edit` buttons without losing data.
   - Final confirmation dialog before placing the order, generated Order ID (`TC-1042+`), receipt, and one-click Quick Reorder.

## Additional UX Improvements
1. **Live Order Status Tracker (`OrderTrackerDialog`):**
   - Accessible from the Confirmation screen (`Track Order Live`).
   - Displays 4 live stages: `Received → Preparing → On the Way / Ready Soon → Completed`.
   - Uses a `javax.swing.Timer` for automatic demo progression plus a manual **`Advance Stage (Demo)`** button for easy classroom presentation.
2. **Session Order History (`OrderHistoryDialog`):**
   - Accessible from Home and Confirmation screens.
   - Lists all orders placed during the current session with order number, total, type, item count, and masked payment summary, with one-click **`Reorder`** for any past order.
3. **Promo / Coupon Codes (`CartPanel` & `AppState`):**
   - Supported demo codes:
     - **`TASTY10`** — 10% off subtotal
     - **`WELCOME5`** — `$2.00` flat discount (when subtotal ≥ `$5.00`)
     - **`FREEDEL`** — waives the delivery fee
   - Transparently shown across Cart, Order Summary, Confirmation receipt, and exported `.txt` receipt.
4. **Favorite Dishes (`MenuPanel` & `AppState`):**
   - Toggle the heart button (`♥` / `♡`) on any menu card to save favorites.
   - Filter instantly with **`Favorites Only ♥`** alongside category and search filters.
5. **Export Receipt as `.txt` (`ConfirmationPanel`):**
   - Save a clean UTF-8 text copy of the order receipt (Arabic or English) via `JFileChooser`.

## How to Open & Run in IntelliJ IDEA
1. Extract `Tasty_Corner_IntelliJ_Project.zip`.
2. Open IntelliJ IDEA → **File → Open** → select the root **`Tasty_Corner`** folder (containing `pom.xml` and `Tasty_Corner.iml`).
3. Ensure **Project SDK** is set to **JDK 17+**.
4. Run `src/main/java/com/tastycorner/Main.java`.

## Run from Terminal (Maven)
```bash
mvn clean compile exec:java
```
