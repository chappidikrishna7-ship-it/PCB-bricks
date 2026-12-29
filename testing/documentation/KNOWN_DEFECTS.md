# Known Application & Backend Defects (Read-Only Inspection Log)

This document tracks real defects discovered during project inspection and testing. Per strict project protection rules, application behavior is documented here rather than silently altered during testing framework setup.

## Critical / High
1. **Plain-Text Customer Passwords (`api/auth/login.php`, `api/register.php`)** — Customer passwords are stored and compared in plain text instead of using `password_hash()` / `password_verify()`.
2. **Weak Admin Password Hashing (`api/admin/auth/login.php`)** — Admin passwords use `md5()` without salt; should migrate to `password_hash()`.
3. **Plain-Text Credential Logging (`login_log.txt`)** — `login.php` endpoints log raw JSON request bodies containing passwords to disk. (These files are excluded from Git pushes.)
4. **SQL String Interpolation (`api/orders/list.php`, `api/auth/account/location.php`, `api/products/update.php`, `api/admin/orders/update_status.php`)** — User-supplied parameters are interpolated directly into SQL queries instead of prepared statements.
5. **Cleartext Traffic Enabled (`AndroidManifest.xml`, `network_security_config.xml`)** — `usesCleartextTraffic="true"` is enabled globally for local HTTP development; should be restricted to debug builds / HTTPS in production.

## Medium
6. **Mocked Android ViewModels** — `OrdersViewModel.kt` and `AdminStockViewModel.kt` return hardcoded mock data instead of calling `ApiService.getOrders()`, `getAdminOrders()`, and `getStockDashboard()`.
7. **Discount Ignored in Buy Now Navigation (`ProductDetailScreen.kt`)** — Navigates to `buy_now/...` using `product.price` instead of `product.final_price`.
8. **Hardcoded Fallback Products (`ProductRepository.kt`)** — `HomeViewModel` seeds `_products` from static local data, which can mask offline/API failures.
9. **Unfinished UI Actions (`TODO`s)** — Profile editing, order cancellation, payment QR submission, and subscription backend sync (`BillingViewModel.kt`) still contain `TODO` placeholders.
10. **Android `allowBackup="true"`** — Should be reviewed or disabled to prevent unencrypted backup of `SharedPreferences` session data.
