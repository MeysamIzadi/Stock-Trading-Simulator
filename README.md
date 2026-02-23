# Multi-Client Stock Trading Simulator

A robust, crash-free, and concurrent stock market simulator built with Java. This project implements a Client-Server architecture utilizing Socket Programming, Thread Pools, and ACID-compliant Database Transactions to simulate real-world trading mechanics.

## ✨ Core Features

* **Concurrency & Scalability:** Utilizes Java's `ExecutorService` (Thread Pooling) to seamlessly handle multiple concurrent users without bottlenecks.
* **ACID-Compliant Transactions:** Integrated with SQLite using manual commit management (`conn.setAutoCommit(false)`). This ensures absolute data integrity, preventing double-spending and ensuring wallet balances never drop below zero.
* **Custom Routing Architecture:** Implements a highly decoupled `PacketRouter` pattern. The network layer is entirely isolated from the business logic, making the system ready for REST API integration.
* **Role-Based Access Control (RBAC):** * **Admin:** Manages the market status (Open/Close), adds new IPO stocks with purchase limits, and monitors all system transactions.
  * **Broker:** Registers regular users, handles wallet deposits, and monitors specific client histories.
  * **Regular User:** Executes trades (Buy/Sell), manages personal portfolios, and tracks wallet balances (evaluating costs dynamically via $Total = Price \times Quantity$).
* **Smart Matching Engine:** Automatically routes orders to Initial Public Offerings (IPO) or the secondary market (Peer-to-Peer) based on stock availability and order book priorities.

## 🛠️ Prerequisites

* **Java Development Kit (JDK):** Version 8 or higher.
* **SQLite JDBC Driver:** Ensure the SQLite JDBC jar file is included in your project's build path/dependencies.

## 🚀 How to Run the Project

To experience the full multi-client environment, you need to start the Server first, followed by as many Clients as you wish.

### 1. Start the Server
The server manages the database (`exchange.db`), routing, and the core matching engine.
* Navigate to the `server_core` or `server` package.
* Run the `MainServer.java` file.
* *Success Indicator:* You will see `Server is running on port 12345...` in the console.

### 2. Start the Clients
Open new, separate terminal windows (or run multiple instances in your IDE) for the clients.

* **For the System Administrator:**
  Run `client.AdminUserAppInstance.java`. This allows you to open the market and add stocks.
* **For Brokers:**
  Run `client.BrokerUserAppInstance.java`. Use this to create new traders and deposit initial funds into their wallets.
* **For Traders/Regular Users:**
  Run `client.RegularUserAppInstance.java`. Log in with the credentials created by the broker to buy, sell, and view your portfolio.

## 📁 Project Structure Highlights

* `/common`: Contains shared resources, Enums (`PacketType`), and Data Transfer Objects (DTOs) implementing `Serializable` for secure network transmission.
* `/server/router`: Contains `PacketRouter.java`, the heart of the system that directs incoming packets to appropriate services based on their payload.
* `/server/service`: Contains the core logic (`RegularUserService`, `AdminService`, `BrokerService`) handling database transactions and order matching.

---
*Developed for Advanced Programming Course.*
