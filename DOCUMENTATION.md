# VaultPay Documentation

This document describes three major VaultPay workflows: authentication, shared-wallet access, and wallet-to-wallet transfers. It follows the current implementation and links to the relevant files.

## 1. Browser transfer flow

### Load the transfer page

1. The browser requests `GET /transactions/transfer`.
2. [`TransactionController.showTransferPage`](src/main/java/com/vaultpay/controller/TransactionController.java) obtains the authenticated user's ID from `CustomUserDetails`.
3. The controller loads:
   - Beneficiaries through `BeneficiaryService.getMyBeneficiaries(userId)`.
   - Wallets the user may transfer from through `WalletService.getTransferableWallets(userId)`.
   - Wallet details for the page model.
4. If there is no transfer request already in the model, it creates a `TransferRequest`, selects the first transferable wallet (if any), and sets its `idempotencyKey` to a server-generated `UUID.randomUUID().toString()`.
5. The controller renders [`transactions/transfer.html`](src/main/resources/templates/transactions/transfer.html). The form contains a hidden `idempotencyKey` field, a source-wallet selector, a beneficiary selector, and an amount input.

`showTransferPage` also adds a separate model attribute named `idempotencyKey` with another UUID. The template's hidden field is bound to `transferRequest.idempotencyKey`, not that separate model attribute, so the key submitted by this form is the one set on `TransferRequest`.

The browser form does not generate the transfer key itself. [`wallet.js`](src/main/resources/static/js/wallet.js) contains UUID generation for an empty element with ID `idempotencyKey`, but it is described there as top-up behavior; the transfer template does not include that script. In the normal transfer-page flow, the hidden input already receives its key from the controller.

### Submit the form

The form submits a standard form POST to `POST /transactions/transfer`, binding fields to [`TransferRequest`](src/main/java/com/vaultpay/dto/TransferRequest.java):

| Form field | Bound value |
| --- | --- |
| `sourceWalletId` | Wallet to debit |
| `recipientUserId` | Selected beneficiary's user ID |
| `amount` | Transfer amount |
| `idempotencyKey` | Server-created unique key for this attempt |

Spring validates the DTO (`@NotNull`, positive IDs, minimum amount, at most two fractional digits, and nonblank idempotency key). If binding or validation fails, the controller repopulates beneficiary and transferable-wallet data and renders the form again. Otherwise it calls `TransactionService.transferMoney(...)`.

On success, the controller puts the returned transaction DTO into a flash attribute and redirects to `/transactions/confirmation`. The confirmation view displays the transaction ID, amount, reference number, and status. If the service throws an exception, the controller redirects back to the transfer page with the exception message as a flash error.

## 2. API transfer request

There is a separate API route in [`TransactionController`](src/main/java/com/vaultpay/controller/TransactionController.java):

```text
POST /api/transactions/transfer
```

It takes `sourceWalletId`, `recipientUserId`, and `amount` as request parameters, and requires the `Idempotency-Key` request header. The sender ID is not accepted from the request: the controller derives it from the authenticated `CustomUserDetails`. It calls the same `TransactionService.transferMoney(...)` method as the browser form and returns the DTO with HTTP `201 Created`.

This endpoint is parameter/header-based (`@RequestParam` and `@RequestHeader`), not a JSON-body endpoint. API clients must generate and retain a unique idempotency key for each logical transfer attempt, then reuse that same key when retrying that attempt.

## 3. Service call sequence

The implementation is [`TransactionServiceImpl.transferMoney`](src/main/java/com/vaultpay/service/impl/TransactionServiceImpl.java). It runs inside a Spring `@Transactional` boundary.

1. **Validate required values.** Reject missing user, wallet, or recipient IDs; a null or non-positive amount; and a missing/blank key.
2. **Load both users.** `UserRepository.findById` verifies that the sender and recipient exist. Transfers to oneself are rejected.
3. **Fingerprint the request.** The service joins sender ID, source wallet ID, recipient user ID, and the normalized amount (`stripTrailingZeros().toPlainString()`) with `|`, hashes the UTF-8 bytes with SHA-256, and stores the lowercase hexadecimal digest as `requestHash`.
4. **Check for a prior attempt.** `IdempotencyRecordRepository.findByUser_IdAndIdempotencyKey` looks up the key in the sender's scope:
   - A matching hash with `SUCCESS` returns the already-created transaction DTO; it does not apply the transfer a second time.
   - A different hash is rejected because the key was reused for a different request.
   - `PROCESSING` is rejected as already processing.
   - `FAILED` is rejected with a prompt to use a new key.
5. **Find and lock the source wallet.** `WalletRepository.findAccessibleWalletByIdForUpdate` selects a wallet owned by or actively shared with the sender and applies a pessimistic write lock. The wallet must be active.
6. **Check permission.** An owner may transfer from their wallet. A non-owner must have an active `WalletAccess` record with `Permission.TRANSFER`.
7. **Check the beneficiary.** `BeneficiaryRepository.existsByUser_IdAndRecipientUser_Id` requires the recipient to be in the sender's beneficiary list.
8. **Load the destination wallet.** `WalletRepository.findFirstByOwner_Id` selects the recipient's first wallet. It must be active and must not be the same wallet as the source.
9. **Check funds.** Reject if the source balance is less than the requested amount.
10. **Create the idempotency record.** Save and flush a record for the sender/key/hash with `RequestStatus.PROCESSING`.
11. **Create the transaction.** Save a `Transaction` with type `TRANSFER`, status `PENDING`, the source and destination wallets, amount, a newly generated UUID reference number, and description `Wallet to wallet transfer`.
12. **Update balances.** Subtract the amount from the source and add it to the destination, then save both wallets.
13. **Write ledger entries.** `LedgerService.recordDebit(...)` records the source-side debit and `LedgerService.recordCredit(...)` records the destination-side credit, each with its resulting balance.
14. **Complete the records.** Change the transaction to `SUCCESS`, link it from the idempotency record, change the request status to `SUCCESS`, and save both.
15. **Return the response.** `convertToDTO` maps the transaction to [`TransactionResponseDTO`](src/main/java/com/vaultpay/dto/TransactionResponseDTO.java).

Because these changes execute in the service's transaction, a runtime failure rolls back the database work performed by that invocation. In the current implementation, the `FAILED` status is handled when an existing record is found, but `transferMoney` does not contain a path that explicitly marks a record `FAILED`.

## 4. Idempotency details

The key identifies a transfer attempt; the request hash prevents accidental reuse of that key for different transfer details.

- **Key creation for browser form:** `UUID.randomUUID()` in `TransactionController.showTransferPage`, included as the hidden `transferRequest.idempotencyKey` value.
- **Key source for API clients:** the caller supplies the `Idempotency-Key` header.
- **Request fingerprint:** SHA-256 over `userId|sourceWalletId|recipientUserId|normalizedAmount`, implemented by the private `generateRequestHash` method in `TransactionServiceImpl`.
- **Database scope/uniqueness:** `idempotency_records` has a unique constraint across `(user_id, idempotency_key)`. This lets separate users use the same string key while preventing one user from recording it twice.
- **Replay result:** a successful retry with the same user, key, and request hash returns the original transaction DTO.

## 5. Tables involved

The entity mappings define these tables. With the current `spring.jpa.hibernate.ddl-auto=update` setting in [`application.properties`](src/main/resources/application.properties), Hibernate updates the schema from the mappings.

| Table | Entity | Role in transfer |
| --- | --- | --- |
| `users` | [`User`](src/main/java/com/vaultpay/entity/User.java) | Sender and recipient records are checked; the sender is referenced by the transaction and idempotency record. |
| `beneficiaries` | [`Beneficiary`](src/main/java/com/vaultpay/entity/Beneficiary.java) | Confirms the sender has registered the recipient. |
| `wallets` | [`Wallet`](src/main/java/com/vaultpay/entity/Wallet.java) | Holds source/destination owners, balances, status, and version; balances are updated. |
| `wallet_access` | [`WalletAccess`](src/main/java/com/vaultpay/entity/WalletAccess.java) | Checks active shared-wallet access and transfer permission for a non-owner sender. |
| `idempotency_records` | [`IdempotencyRecord`](src/main/java/com/vaultpay/entity/IdempotencyRecord.java) | Stores the user/key uniqueness pair, request hash, request status, and associated transaction. |
| `transactions` | [`Transaction`](src/main/java/com/vaultpay/entity/Transaction.java) | Stores the transfer's participants, amount, type/status, reference number, and description. |
| `ledger_entries` | [`LedgerEntry`](src/main/java/com/vaultpay/entity/LedgerEntry.java) | Stores one `DEBIT` entry for the source wallet and one `CREDIT` entry for the destination wallet, including each balance after the entry. |

All of these entities inherit `id` and `createdAt` from [`BaseEntity`](src/main/java/com/vaultpay/entity/BaseEntity.java). The transfer creates one `transactions` row, one `idempotency_records` row, and two `ledger_entries` rows when it succeeds.

## 6. Main implementation files

- Page and API routes, request mapping, validation result handling, redirects: [`TransactionController.java`](src/main/java/com/vaultpay/controller/TransactionController.java)
- Transfer page fields and hidden idempotency input: [`transfer.html`](src/main/resources/templates/transactions/transfer.html)
- Form DTO and field constraints: [`TransferRequest.java`](src/main/java/com/vaultpay/dto/TransferRequest.java)
- Transfer checks, idempotency, balance updates, transaction lifecycle, DTO mapping: [`TransactionServiceImpl.java`](src/main/java/com/vaultpay/service/impl/TransactionServiceImpl.java)
- Service contract: [`TransactionService.java`](src/main/java/com/vaultpay/service/TransactionService.java)
- Transferable-wallet lookup and active/shared wallet behavior: [`WalletServiceImpl.java`](src/main/java/com/vaultpay/service/impl/WalletServiceImpl.java)
- Wallet ownership/access query and source-wallet lock: [`WalletRepository.java`](src/main/java/com/vaultpay/repository/WalletRepository.java)
- Idempotency table mapping and unique constraint: [`IdempotencyRecord.java`](src/main/java/com/vaultpay/entity/IdempotencyRecord.java)
- Idempotency lookups: [`IdempotencyRecordRepository.java`](src/main/java/com/vaultpay/repository/IdempotencyRecordRepository.java)
- Ledger-entry creation: [`LedgerServiceImpl.java`](src/main/java/com/vaultpay/service/impl/LedgerServiceImpl.java)
- Confirmation page: [`confirmation.html`](src/main/resources/templates/transactions/confirmation.html)

## 7. Authentication flow

VaultPay supports browser-based login/registration pages and JSON API endpoints. Both use `AuthService`; browser requests receive a JWT in a cookie, while API responses include the JWT in the response body.

### Register

**Browser flow**

1. `GET /register` renders the Thymeleaf registration form.
2. The browser submits `POST /register` as form fields for full name, email, phone, and password. The form binds to and validates [`RegisterRequest`](src/main/java/com/vaultpay/dto/RegisterRequest.java).
3. [`AuthPageController.processRegister`](src/main/java/com/vaultpay/controller/AuthPageController.java) calls `AuthService.register(...)`.
4. On success, the page redirects to `/login?registered`; the user then logs in. This page flow does not set the token returned by the service as a cookie during registration.

**REST flow**

`POST /api/auth/register` accepts a JSON `RegisterRequest` and returns HTTP `201 Created` with an [`AuthResponse`](src/main/java/com/vaultpay/dto/AuthResponse.java), including the JWT.

**Registration service work**

[`AuthServiceImpl.register`](src/main/java/com/vaultpay/service/impl/AuthServiceImpl.java):

1. Trims and lowercases email; trims phone and treats blank phone as absent.
2. Rejects an already-used email or phone.
3. Creates an active `CUSTOMER` user, storing the password encoded through the BCrypt `PasswordEncoder`.
4. Saves the user, then calls `WalletService.createWallet(userId)` to create the customer's initial wallet.
5. Builds an auth response and JWT.

The registration form and DTO require phone, and the password must be 6-100 characters with at least one letter, one digit, and one non-alphanumeric character.

### Login

**Browser flow**

1. `GET /` or `GET /login` renders [`login.html`](src/main/resources/templates/auth/login.html).
2. The browser submits email and password to `POST /login`.
3. [`AuthPageController.processLogin`](src/main/java/com/vaultpay/controller/AuthPageController.java) validates the fields and calls `AuthService.login(...)`.
4. On success, it sets the `VAULTPAY_TOKEN` cookie as HttpOnly, `SameSite=Lax`, path `/`, and with an expiration derived from the JWT lifetime. Admins are redirected to `/admin/dashboard`; customers are redirected to `/wallet/dashboard/{userId}`.
5. The page controller returns a generic invalid-email-or-password message when login throws a runtime exception.

**REST flow**

`POST /api/auth/login` accepts a JSON [`LoginRequest`](src/main/java/com/vaultpay/dto/LoginRequest.java) and returns HTTP `200 OK` with `AuthResponse`. API clients use the returned token as `Authorization: Bearer <token>` on protected requests.

**Login service work**

[`AuthServiceImpl.login`](src/main/java/com/vaultpay/service/impl/AuthServiceImpl.java) normalizes the email, delegates credential checking to Spring Security's `AuthenticationManager`, loads the user, rejects blocked or inactive accounts, and generates a JWT. [`CustomUserDetailsService`](src/main/java/com/vaultpay/security/CustomUserDetailsService.java) loads the account by normalized email; [`PasswordConfig`](src/main/java/com/vaultpay/config/PasswordConfig.java) supplies the BCrypt encoder.

### Protected requests and logout

[`JwtAuthenticationFilter`](src/main/java/com/vaultpay/security/JwtAuthenticationFilter.java) runs once per request. It checks for a `Bearer ` token first, then the `VAULTPAY_TOKEN` cookie. When a token is present, it extracts the subject email, loads the current `UserDetails`, validates the signature and expiry through [`JwtService`](src/main/java/com/vaultpay/security/JwtService.java), and places an authenticated principal and its authorities in Spring's security context.

[`SecurityConfig`](src/main/java/com/vaultpay/config/SecurityConfig.java) makes `/api/auth/**`, `/login`, and `/register` public; admin routes require `ADMIN`; wallet, beneficiary, transaction, and customer ledger routes require `CUSTOMER`; and other routes require authentication. The application uses stateless sessions. Unauthenticated API requests receive 401; unauthenticated browser requests are redirected to `/login`.

`POST /logout` expires the browser cookie and clears the current security context, then redirects to the login page. The route does not persist a server-side token revocation.

**Configuration note:** [`JwtService`](src/main/java/com/vaultpay/security/JwtService.java) reads `jwt.secret` and `jwt.expiration-ms`, while the current [`application.properties`](src/main/resources/application.properties) declares `vaultpay.jwt.secret` and `vaultpay.jwt.expiration`. Those property names do not match, so the current entries do not override the JWT service's property placeholders.

### Authentication files

- Browser login, registration, logout, and cookie creation: [`AuthPageController.java`](src/main/java/com/vaultpay/controller/AuthPageController.java)
- REST login and registration routes: [`AuthController.java`](src/main/java/com/vaultpay/controller/AuthController.java)
- Registration/login business logic: [`AuthServiceImpl.java`](src/main/java/com/vaultpay/service/impl/AuthServiceImpl.java)
- Request and response DTOs: [`RegisterRequest.java`](src/main/java/com/vaultpay/dto/RegisterRequest.java), [`LoginRequest.java`](src/main/java/com/vaultpay/dto/LoginRequest.java), and [`AuthResponse.java`](src/main/java/com/vaultpay/dto/AuthResponse.java)
- Login and registration forms: [`login.html`](src/main/resources/templates/auth/login.html) and [`register.html`](src/main/resources/templates/auth/register.html)
- JWT filter, token service, user lookup, password encoder, and access rules: [`JwtAuthenticationFilter.java`](src/main/java/com/vaultpay/security/JwtAuthenticationFilter.java), [`JwtService.java`](src/main/java/com/vaultpay/security/JwtService.java), [`CustomUserDetailsService.java`](src/main/java/com/vaultpay/security/CustomUserDetailsService.java), [`PasswordConfig.java`](src/main/java/com/vaultpay/config/PasswordConfig.java), and [`SecurityConfig.java`](src/main/java/com/vaultpay/config/SecurityConfig.java)

## 8. Shared-wallet workflow

A shared wallet remains owned by its primary customer. Sharing grants another registered customer access to that same wallet; it does not create a second wallet or transfer its balance. The relationship and permission are stored in `wallet_access`.

### Invite a member

1. The owner opens the share page at `GET /wallet/share/{userId}/{walletId}`. The page [`share-wallet.html`](src/main/resources/templates/share-wallet.html) asks for the registered member's user ID and a permission.
2. The browser submits `POST /wallet/share/{userId}/{walletId}`.
3. [`WalletPageController`](src/main/java/com/vaultpay/controller/WalletPageController.java) checks the path's `userId` matches the authenticated principal, validates the request, and calls `WalletService.shareWallet(...)`.
4. [`WalletServiceImpl.shareWallet`](src/main/java/com/vaultpay/service/impl/WalletServiceImpl.java) requires the requester to own the active wallet, the target to be a different existing customer, and the permission not to be `OWNER`.
5. It creates a `WalletAccess` row with `PENDING` status, or resets an existing non-active row to `PENDING` with the selected permission. An already-active relationship is rejected.
6. The target customer visits `GET /wallet/invitations/{userId}` to see pending invites and submits `POST /wallet/accept/{userId}/{walletId}` to accept one. Acceptance changes the row to `ACTIVE`, provided the wallet is still active.

### Permissions and what they allow

The available permissions are declared in [`Permission`](src/main/java/com/vaultpay/entity/Permission.java):

| Permission | Current behavior |
| --- | --- |
| `VIEWER` | Active shared access; the user can access wallets exposed through the accessible-wallet queries, but this permission does not satisfy the transfer or top-up permission checks. |
| `TOP_UP` | Allows the active shared member to top up the wallet, as checked by `WalletServiceImpl.hasTopUpPermission`. |
| `TRANSFER` | Allows the active shared member to transfer from the wallet, as checked by `TransactionServiceImpl.transferMoney`. |
| `OWNER` | Represents the primary owner; it cannot be assigned to a shared member. |

These are operation-specific checks: top-up requires `TOP_UP`, and transfer requires `TRANSFER`. `WalletService.getAccessibleWallets` includes active shared wallets regardless of the selected permission, while `getTransferableWallets` filters to active wallets owned by the user or shared with active `TRANSFER` permission. Transfer pages therefore include eligible shared wallets as source choices, and the transfer service independently checks permission again when processing the request.

### Manage members and access

- `GET /wallet/shared-members/{userId}/{walletId}` displays active members. It first verifies the requester has active access to the wallet.
- An owner can submit `POST /wallet/permission/{userId}/{walletId}/{targetUserId}` to change an active member's permission. Only the wallet's primary owner can do this; changing the owner's permission and assigning `OWNER` to a member are rejected.
- An owner can submit `POST /wallet/revoke/{userId}/{walletId}/{targetUserId}` to change the member's access status to `REVOKED`. The row is retained rather than deleted.
- The page controller verifies the URL `userId` matches the authenticated user. The service layer separately verifies wallet ownership for owner-only operations.
- Shared members can access the shared-members page if they have active wallet access, but the page only renders permission-update and revoke controls for the owner.

`AccessStatus` is `PENDING`, `ACTIVE`, or `REVOKED` ([`AccessStatus.java`](src/main/java/com/vaultpay/entity/AccessStatus.java)). A unique constraint on `(user_id, wallet_id)` in [`WalletAccess`](src/main/java/com/vaultpay/entity/WalletAccess.java) keeps one access row per user and wallet. The invite is accepted by the invited user; only the owner can issue, update, or revoke access.

### Shared-wallet effect on transfers

When an active member with `TRANSFER` permission initiates a transfer, the transfer's authenticated user ID is the member, but the source wallet is the owner's shared wallet. The transfer uses the same service flow and persistence described above: it debits that wallet, credits the recipient's wallet, records the initiating user on the transaction/idempotency record, and writes ledger entries for both wallets. The transfer service checks active access and `TRANSFER` permission itself, so a client-provided wallet ID alone does not grant transfer authority.

### Shared-wallet files

- Page routes, authenticated-user/path ID check, invite acceptance, permission changes, and revocation: [`WalletPageController.java`](src/main/java/com/vaultpay/controller/WalletPageController.java)
- Share, invitations, access status, member management, and transferable-wallet filtering: [`WalletServiceImpl.java`](src/main/java/com/vaultpay/service/impl/WalletServiceImpl.java)
- Access and permission entities/enums: [`WalletAccess.java`](src/main/java/com/vaultpay/entity/WalletAccess.java), [`Permission.java`](src/main/java/com/vaultpay/entity/Permission.java), and [`AccessStatus.java`](src/main/java/com/vaultpay/entity/AccessStatus.java)
- Shared-wallet forms and member views: [`share-wallet.html`](src/main/resources/templates/share-wallet.html), [`wallet-invitations.html`](src/main/resources/templates/wallet-invitations.html), and [`shared-members.html`](src/main/resources/templates/shared-members.html)
- Wallet ownership/access queries: [`WalletRepository.java`](src/main/java/com/vaultpay/repository/WalletRepository.java) and [`WalletAccessRepository.java`](src/main/java/com/vaultpay/repository/WalletAccessRepository.java)
