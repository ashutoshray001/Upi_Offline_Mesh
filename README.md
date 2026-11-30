# UPI Offline Mesh — Demo

A Spring Boot application demonstrating offline UPI-style payment transfer through a simulated Bluetooth-like mesh network.

Imagine you're in a basement with no internet connection. You want to send ₹500 to someone. Instead of requiring an immediate internet connection, the payment packet can travel between nearby devices through a simulated mesh network until a device with internet connectivity reaches the backend and uploads it for processing.

This project demonstrates the backend workflow of offline payment transmission, encrypted packet handling, duplicate prevention and payment settlement using a software-based mesh simulation.

## Features

- Offline payment simulation
- Mesh-based packet forwarding
- Hybrid RSA and AES encryption
- Duplicate transaction prevention
- Secure payment packet transmission
- Backend payment processing
- Payment settlement simulation
- Simulated bridge devices with internet connectivity

## Architecture

1. **Payment Creation**  
   A payment instruction is generated containing the sender, receiver, amount and transaction details.

2. **Encryption**  
   The payment payload is encrypted before it is transferred through the mesh network.

3. **Mesh Transmission**  
   The encrypted packet is forwarded between simulated devices without requiring every device to have internet connectivity.

4. **Bridge Node**  
   A device with internet connectivity forwards the stored payment packets to the backend.

5. **Backend Processing**  
   The backend receives the packet, processes it, verifies the required information and prevents duplicate processing.

6. **Settlement**  
   The payment is processed and the simulated account balances and transaction records are updated.

## Technologies Used

- Java
- Spring Boot
- Maven
- RSA Encryption
- AES Encryption
- REST APIs
- ConcurrentHashMap
- HTML/CSS (if applicable to the dashboard)

## Project Structure

```text
upi-offline-mesh/
├── src/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## How to Run

### Prerequisites

- Java 17
- Maven (or Maven Wrapper)
- IDE such as IntelliJ IDEA or VS Code

### Run the Application

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Or run the Spring Boot main
