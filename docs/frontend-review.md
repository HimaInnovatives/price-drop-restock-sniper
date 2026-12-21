# Frontend Review – Price Drop & Restock Sniper

## 1. Project Overview

The main user journey is product-link based.

A customer copies a product URL from an e-commerce website, pastes it into the application, views the identified product details, and configures price-drop and restock alerts.

## 2. Existing Frontend Modules

| Module | Current Status |
|---|---|
| Login | UI completed; backend integration pending |
| Signup | UI completed; backend integration pending |
| Customer Dashboard | Basic UI completed |
| Add Product | Product URL-based workflow implemented with mock product preview |
| Watchlist | Displays products from existing API |
| Product Details | Displays product information and price history |
| Alert Settings | Email and Telegram preference UI |
| Alert History | Static notification history table |

## 3. Product URL Submission

The Add Product page should support:

- Product URL input field.
- Fetch Product button.
- Loading indicator during URL processing.
- Backend URL resolution.
- Product preview after successful resolution.

## 4. Product Preview

After resolving the URL, display:

- Retailer name.
- Product name.
- Product image.
- Current price.
- Stock status.
- Original product URL.

## 5. URL Validation and Error Handling

The frontend should handle:

- Empty URL.
- Invalid URL.
- Unsupported retailer.
- Product not found.
- Product unavailable.
- Backend or network errors.

Display clear messages for each situation.

## 6. Target Price and Alert Preferences

The customer should be able to configure:

- Target price.
- Enable Price Drop Alert.
- Enable Restock Alert.
- Save or track product.

These preferences should be associated with the customer's tracked product.

## 7. Watchlist Integration

The Watchlist should display:

- Product name and image.
- Retailer name.
- Current price.
- Target price.
- Stock status.
- Price-drop preference.
- Restock preference.

It should display products tracked by the logged-in customer.

## 8. Alert Settings Integration

The Alert Settings page should manage notification channels:

- Email notifications.
- Telegram notifications.

These global notification preferences should remain separate from individual product alert preferences.

## 9. Alert History Integration

The Alert History page should display:

- Product name.
- Retailer.
- Alert type.
- Previous price.
- Current price.
- Notification date and time.
- Delivery status.

It should display notification records belonging to the logged-in customer.

## 10. JWT Authentication

Frontend preparation should include:

- Login and Signup UI.
- Authenticated API requests.
- JWT Bearer token integration.
- User-specific Watchlist.
- User-specific Alert Settings.
- User-specific Notification History.

Final implementation will follow the backend team's confirmed JWT instructions and API contracts.

## 11. API Contract Dependencies

The following API contracts are awaited from the backend team:

- Signup and Login.
- Product URL resolution.
- Product subscriptions.
- Alert Settings.
- Notification History.
- JWT authentication instructions.

No new backend endpoints or response structures are assumed in this review.

## 12. Conclusion

The existing customer-facing frontend pages have been reviewed.

The next implementation phase will begin after the backend team shares finalized and tested API contracts.

Admin, developer and store-owner dashboards are outside the current implementation scope.