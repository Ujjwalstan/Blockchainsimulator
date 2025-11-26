# Blockchain Simulator (Java)

A minimal blockchain simulator written in Java.

## Features

- `Block` and `Blockchain` classes  
- Transactions (sender, recipient, amount, timestamp)  
- SHA-256 hashing of block data  
- Proof-of-work (PoW) mining with configurable difficulty  
- Chain integrity verification  
- Pretty-printed JSON output of the blockchain using Gson  

---

## 1. Project Structure

Simple layout for GitHub:

```text
.
├── BlockchainSimulator.java
└── README.md
```

You also need the Gson library on your classpath.

---

## 2. Requirements

- Java 8 or higher  
- [Gson](https://github.com/google/gson) library  

Download `gson-x.x.x.jar` from the Gson releases page and place it next to the Java file.

---

## 3. How to Compile and Run

Assume `gson-2.11.0.jar` is in the same directory.

```bash
javac -cp gson-2.11.0.jar BlockchainSimulator.java
java -cp .:gson-2.11.0.jar BlockchainSimulator
```

On Windows, replace `:` with `;`:

```bash
java -cp .;gson-2.11.0.jar BlockchainSimulator
```

---

## 4. What the Program Does

1. Initializes a blockchain with:
   - A **genesis block**
   - Configurable **difficulty** (leading zeros in hash)
   - **Mining reward**

2. Adds a few **transactions**:
   - `Alice -> Bob`
   - `Bob -> Charlie`
   - `Charlie -> Alice`
   - `Alice -> Dave`
   - Plus automatic reward transactions from `SYSTEM` to the miner.

3. Mines the pending transactions into new blocks.  

4. Verifies the whole chain with `isChainValid()`.  

5. Prints the full chain as **pretty JSON** to the console.

---

## 5. Sample JSON Chain Output (Truncated)

Your actual values will differ (timestamps & hashes), but the structure looks like this:

```json
[
  {
    "index": 0,
    "timestamp": 1732612345678,
    "transactions": [
      {
        "sender": "SYSTEM",
        "recipient": "Genesis",
        "amount": 0.0,
        "timestamp": 1732612345678
      }
    ],
    "previousHash": "0",
    "hash": "0000a9f3e1c4d0f9c76f3a...d1b",
    "nonce": 92834,
    "difficulty": 4
  },
  {
    "index": 1,
    "timestamp": 1732612350000,
    "transactions": [
      {
        "sender": "Alice",
        "recipient": "Bob",
        "amount": 5.0,
        "timestamp": 1732612350000
      }
    ],
    "previousHash": "0000a9f3e1c4d0f9c76f3a...d1b",
    "hash": "0000baf83d0e1b12fcd091...2a0",
    "nonce": 517293,
    "difficulty": 4
  }
]
```

---

## 6. Flow Diagram (High-Level)

```mermaid
flowchart TD
    A[Start] --> B[Initialize Blockchain<br/>Create Genesis Block]
    B --> C[Add Transaction(s)<br/>to Pending List]
    C --> D[Mine Pending Transactions<br/>Create New Block]
    D --> E[Add Block to Chain]
    E --> F[Verify Chain Integrity<br/>(isChainValid)]
    F --> G[Output Blockchain as JSON]
    G --> H[End]
```

---

## 7. Key Concepts

### Block

- Fields:
  - `index`, `timestamp`, `transactions`, `previousHash`, `hash`, `nonce`, `difficulty`
- `calculateHash()`:
  - Concatenates all fields and transaction data
  - Applies **SHA-256** using `MessageDigest`
- `mineBlock()`:
  - Increments `nonce` in a loop
  - Recalculates `hash` until it has `difficulty` leading `0`s

### Blockchain

- Holds:
  - `List<Block> chain`
  - `List<Transaction> pendingTransactions`
  - `difficulty`, `miningReward`
- `minePendingTransactions(minerAddress)`:
  - Creates a block from pending transactions
  - Mines it using PoW
  - Adds it to the chain
  - Clears pending transactions
  - Adds a reward transaction for the miner
- `isChainValid()`:
  - Recomputes each block hash
  - Verifies `previousHash` links are correct

---

## 8. Extending the Project

Possible extensions:

- Add a JavaFX UI to visualize blocks and transactions  
- Persist the blockchain to a file or database  
- Add digital signatures (public/private keys) for transactions  
- Simulate a small peer-to-peer network  

---

## 9. License

Add your preferred license here (e.g., MIT, Apache 2.0).
