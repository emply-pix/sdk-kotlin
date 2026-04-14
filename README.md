# Emply Kotlin SDK

Kotlin SDK for the [Emply](https://emply.com.br) PIX payment processing API. Built with Ktor Client, kotlinx.serialization, and Kotlin coroutines.

## Requirements

- Kotlin 1.9+
- JDK 17+

## Installation

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("com.emply:emply-sdk:1.0.0")
}
```

### Gradle (Groovy)

```groovy
dependencies {
    implementation 'com.emply:emply-sdk:1.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>com.emply</groupId>
    <artifactId>emply-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Quick Start

```kotlin
import com.emply.sdk.Emply
import com.emply.sdk.models.*

suspend fun main() {
    // Environment is auto-detected from the key prefix
    val emply = Emply(apiKey = "sk_sandbox_your_key_here")

    emply.use { client ->
        // Create a client
        val customer = client.clients.create(
            ClientCreate(
                name = "Maria Silva",
                cpfCnpj = "12345678901",
                email = "maria@example.com",
                phone = "11999999999"
            )
        )
        println("Created client: ${customer.id}")

        // Create a PIX charge
        val charge = client.charges.create(
            ChargeCreate(
                amountCents = 5000,
                description = "Monthly subscription",
                type = ChargeType.INSTANT,
                clientId = customer.id
            )
        )
        println("Charge created: ${charge.id}")
        println("PIX QR Code: ${charge.qrCodeText}")

        // Simulate payment (sandbox only)
        val paid = client.charges.simulatePayment(charge.id)
        println("Charge status: ${paid.status}")

        // Check balance
        val balance = client.statements.balance()
        println("Available: R$ ${balance.availableCents / 100.0}")
    }
}
```

## Resources

### Charges

```kotlin
// Create an instant PIX charge
val charge = emply.charges.create(
    ChargeCreate(amountCents = 10000, description = "Order #123")
)

// Create a charge with due date (COBV)
val cobv = emply.charges.create(
    ChargeCreate(
        amountCents = 25000,
        description = "Invoice #456",
        type = ChargeType.COBV,
        dueDate = "2026-05-01T00:00:00Z"
    )
)

// Create installment charges (CARNEPIX)
val carne = emply.charges.create(
    ChargeCreate(
        amountCents = 30000,
        description = "Plan - 3 installments",
        type = ChargeType.CARNEPIX,
        installments = 3,
        installmentInterval = 30
    )
)

// List charges with filters
val charges = emply.charges.list(
    ChargeListParams(status = ChargeStatus.PENDING, page = 0, size = 10)
)

// Get a specific charge
val found = emply.charges.get("charge-uuid")

// Cancel a pending charge
val cancelled = emply.charges.cancel("charge-uuid")

// Refund a paid charge (full)
val refunded = emply.charges.refund("charge-uuid")

// Refund a paid charge (partial)
val partial = emply.charges.refund(
    "charge-uuid",
    ChargeRefund(amountCents = 2500)
)

// List installments in a group
val installments = emply.charges.listGroup("group-uuid")

// Cancel all pending installments
val cancelledGroup = emply.charges.cancelGroup("group-uuid")

// Simulate payment (sandbox only)
val paid = emply.charges.simulatePayment("charge-uuid")
```

### Clients

```kotlin
// Create a client
val client = emply.clients.create(
    ClientCreate(
        name = "Maria Silva",
        cpfCnpj = "12345678901",
        email = "maria@example.com",
        phone = "11999999999"
    )
)

// List clients with search
val clients = emply.clients.list(
    ClientListParams(search = "Maria", page = 0, size = 20)
)

// Update a client
val updated = emply.clients.update(
    client.id,
    ClientUpdate(phone = "11888888888")
)

// Delete a client
emply.clients.delete(client.id)
```

### Subscriptions

```kotlin
// Create a monthly subscription
val sub = emply.subscriptions.create(
    SubscriptionCreate(
        name = "Premium Plan",
        clientId = "client-uuid",
        amountCents = 9900,
        interval = SubscriptionInterval.MONTHLY,
        description = "Monthly premium plan",
        startDate = "2026-05-01"
    )
)

// List active subscriptions
val subs = emply.subscriptions.list(
    SubscriptionListParams(status = SubscriptionStatus.ACTIVE)
)

// Pause a subscription
val paused = emply.subscriptions.pause(sub.id)

// Resume a paused subscription
val resumed = emply.subscriptions.resume(sub.id)

// Cancel a subscription
val cancelled = emply.subscriptions.cancel(sub.id)
```

### Transactions

```kotlin
// List transactions
val txns = emply.transactions.list(
    TransactionListParams(page = 0, size = 50)
)

// Get a specific transaction
val txn = emply.transactions.get("transaction-uuid")
```

### Statements

```kotlin
// Get statement for a date range
val statement = emply.statements.get(
    StatementParams(startDate = "2026-04-01", endDate = "2026-04-30")
)

// Get current balance
val balance = emply.statements.balance()
println("Available: ${balance.availableCents} cents")
println("Pending:   ${balance.pendingCents} cents")
println("Total:     ${balance.totalCents} cents")
```

### Webhooks

```kotlin
// Create a webhook config
val hook = emply.webhooks.create(
    WebhookConfigCreate(
        url = "https://example.com/webhook",
        events = listOf(
            WebhookEvents.CHARGE_PAID,
            WebhookEvents.CHARGE_CANCELLED
        ),
        secret = "my-webhook-secret"
    )
)

// List webhook configs
val hooks = emply.webhooks.list()

// Update a webhook config
val updated = emply.webhooks.update(
    hook.id,
    WebhookConfigUpdate(events = WebhookEvents.ALL)
)

// View delivery history
val deliveries = emply.webhooks.listDeliveries(hook.id)

// Delete a webhook config
emply.webhooks.delete(hook.id)
```

## Webhook Signature Verification

Verify incoming webhook payloads using HMAC-SHA256:

```kotlin
import com.emply.sdk.WebhookVerifier

val verifier = WebhookVerifier(secret = "my-webhook-secret")

// In your HTTP handler (e.g., Ktor server route):
fun handleWebhook(requestBody: String, signatureHeader: String) {
    if (!verifier.verify(requestBody, signatureHeader)) {
        // Return 401 - invalid signature
        return
    }
    // Process the webhook event
}
```

The signature header name is available as `WebhookVerifier.SIGNATURE_HEADER` (`X-Webhook-Signature`).

## Error Handling

All API errors throw `EmplyException`:

```kotlin
import com.emply.sdk.EmplyException

try {
    val charge = emply.charges.get("nonexistent-uuid")
} catch (e: EmplyException) {
    println("Status: ${e.statusCode}")     // 404
    println("Detail: ${e.detail}")         // "Charge not found"
    println("Not found: ${e.isNotFound}")  // true

    // Rate limiting
    if (e.isRateLimited) {
        val waitSeconds = e.retryAfter ?: 60
        println("Rate limited. Retry after $waitSeconds seconds.")
    }
}
```

Convenience properties on `EmplyException`:
- `isUnauthorized` (401)
- `isForbidden` (403)
- `isNotFound` (404)
- `isConflict` (409)
- `isValidationError` (422)
- `isRateLimited` (429)
- `isServerError` (5xx)

## Idempotency

POST requests support idempotency keys to prevent duplicate operations:

```kotlin
val charge = emply.charges.create(
    ChargeCreate(amountCents = 5000, description = "Order #789"),
    idempotencyKey = "order-789-charge"
)
```

## Environment Detection

The SDK auto-detects the environment from the API key prefix:

```kotlin
val sandbox = Emply(apiKey = "sk_sandbox_xxx")
println(sandbox.environment)  // SANDBOX

val production = Emply(apiKey = "sk_live_xxx")
println(production.environment)  // PRODUCTION
```

## Custom Base URL

```kotlin
val emply = Emply(
    apiKey = "sk_live_xxx",
    baseUrl = "https://custom-api.example.com/api/v1"
)
```

## License

MIT
