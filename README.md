About the Project:    
This project demonstrates the basic working principles of blockchain technology through a Java-based simulation. It allows users to create wallets, perform transactions, maintain balances, and store wallet information using an SQLite database.
The project was developed to understand blockchain concepts such as blocks, transactions, hashing, and the linking of blocks through cryptographic hashes.

Features:
- Multiple wallet support
- Wallet balance management
- Sending and receiving transactions
- Transaction validation
- Block creation
- SHA-256 hashing
- Blockchain verification
- SQLite database integration
- Persistent wallet balance storage
- Transaction history management

Technologies Used:
- Java – Core programming language
- SQLite – Database management
- SQLite JDBC – Java-to-database connectivity
- SHA-256 – Cryptographic hashing
- Visual Studio Code – Development environment

How It Works
1. The application initializes the blockchain and wallets.
2. Users can initiate transactions between wallets.
3. Transactions are validated before being processed.
4. Valid transactions are added to blocks.
5. Each block receives a SHA-256 hash.
6. Blocks are linked using the previous block's hash.
7. SQLite is used to store wallet balance information.

The simulator initially uses three wallets:
- AP
- ANS
- AK

Learning Objectives:
- Understanding blockchain architecture
- Learning how blocks and transactions work
- Understanding cryptographic hashing
- Implementing basic blockchain validation
- Connecting Java applications with SQLite databases

Installation and Execution:
Requirements: Java JDK 17 or later, SQLite JDBC Driver, Visual Studio Code or any Java-compatible IDE

Running the Project:
- Clone or download this repository.
- Make sure Java JDK is installed.
- Open the project folder in your terminal.
- Compile the Java files using: javac -cp ".;sqlite-jdbc-3.54.1.0.jar" *.java
- Run the application Using: java -cp ".;sqlite-jdbc-3.54.1.0.jar" Main
- Note: The commands above are intended for Windows. On Linux or macOS, replace the semicolon (;) in the classpath with a colon (:).

The SQLite JDBC driver allows the Java application to communicate with the SQLite database.

