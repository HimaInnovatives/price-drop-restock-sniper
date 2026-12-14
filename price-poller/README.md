# Price Poller

## Overview

The Price Poller is a Spring Boot module in the Price Drop & Restock Sniper project. It periodically fetches product information from the Mock Store and detects price drops and restocks.

## Technologies Used

- Java 21
- Spring Boot
- Maven
- Spring RestClient
- SLF4J Logging
- JUnit 5
- Mockito

## Features

- Fetches product details from the Mock Store.
- Automatically polls products every 30 seconds.
- Maintains previous product information using ConcurrentHashMap.
- Compares previous and current prices.
- Detects price drops.
- Detects products returning to stock.
- Creates PriceDropEvent and RestockEvent objects.
- Logs polling activity and detected events using SLF4J.
- Handles API failures without stopping the scheduled polling process.
- Preserves previous product data when a fetch fails.

## API Endpoint

**Poll a product**

```http
GET http://localhost:8082/poller/products/{id}
```

Example:

```http
GET http://localhost:8082/poller/products/1
```

## Running the Application

1. Start the Mock Store application on port 8081.
2. Open the `price-poller` directory.
3. Configure Java 21.
4. Run:

```powershell
.\mvnw.cmd spring-boot:run
```

The Price Poller starts on port 8082.

## Running Tests

Run:

```powershell
.\mvnw.cmd clean test
```

## Test Coverage

- First product poll.
- Price drop detection.
- Restock detection.
- Unchanged price and stock.
- Failed request handling.
- Previous product data preservation.

## Current Status

Price polling, price-drop detection, restock detection, logging, and unit testing are implemented.

**Note:** Event objects are currently created locally. RabbitMQ event publishing and database integration are pending integration with the respective team modules.