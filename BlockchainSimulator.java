import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Simple Blockchain Simulator
 *
 * Features:
 *  - Block and Blockchain classes
 *  - Transactions with sender, recipient, amount
 *  - SHA-256 hashing
 *  - Proof-of-work (mining) with configurable difficulty
 *  - Chain integrity verification
 *  - Pretty-printed JSON output of the chain
 */
public class BlockchainSimulator {

    public static void main(String[] args) {
        // Difficulty: number of leading zeros required in block hash
        int difficulty = 4;

        // Mining reward for each mined block
        double miningReward = 10.0;

        Blockchain blockchain = new Blockchain(difficulty, miningReward);

        System.out.println("Creating and mining block 1...");
        blockchain.addTransaction(new Transaction("Alice", "Bob", 5.0));
        blockchain.minePendingTransactions("Miner-1");

        System.out.println("Creating and mining block 2...");
        blockchain.addTransaction(new Transaction("Bob", "Charlie", 2.5));
        blockchain.addTransaction(new Transaction("Charlie", "Alice", 1.0));
        blockchain.minePendingTransactions("Miner-1");

        System.out.println("Creating and mining block 3...");
        blockchain.addTransaction(new Transaction("Alice", "Dave", 3.75));
        blockchain.minePendingTransactions("Miner-2");

        System.out.println("\nIs blockchain valid? " + blockchain.isChainValid());

        // Print chain as formatted JSON
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(blockchain.getChain());
        System.out.println("\n=== BLOCKCHAIN JSON OUTPUT ===");
        System.out.println(json);
    }
}

/**
 * Represents a simple transaction.
 */
class Transaction {

    private final String sender;
    private final String recipient;
    private final double amount;
    private final long timestamp;

    public Transaction(String sender, String recipient, double amount) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.timestamp = new Date().getTime();
    }

    public String getSender() {
        return sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public double getAmount() {
        return amount;
    }

    public long getTimestamp() {
        return timestamp;
    }
}

/**
 * Represents a block in the blockchain.
 */
class Block {

    private final int index;
    private final long timestamp;
    private final List<Transaction> transactions;
    private final String previousHash;
    private String hash;
    private long nonce;
    private final int difficulty;

    public Block(int index,
                 List<Transaction> transactions,
                 String previousHash,
                 int difficulty) {
        this.index = index;
        this.timestamp = new Date().getTime();
        this.transactions = new ArrayList<>(transactions);
        this.previousHash = previousHash;
        this.difficulty = difficulty;
        this.hash = calculateHash();
    }

    /**
     * Calculates the SHA-256 hash of the block's contents.
     */
    public String calculateHash() {
        StringBuilder data = new StringBuilder();
        data.append(index)
            .append(timestamp)
            .append(previousHash)
            .append(nonce)
            .append(difficulty);

        // Append transaction data in a deterministic way
        for (Transaction tx : transactions) {
            data.append(tx.getSender())
                .append(tx.getRecipient())
                .append(tx.getAmount())
                .append(tx.getTimestamp());
        }

        return CryptoUtil.applySha256(data.toString());
    }

    /**
     * Performs proof-of-work by finding a nonce that produces a hash
     * with the required number of leading zeros.
     */
    public void mineBlock() {
        String targetPrefix = "0".repeat(difficulty);

        while (!hash.startsWith(targetPrefix)) {
            nonce++;
            hash = calculateHash();
        }

        System.out.println("Block mined! Index: " + index + " | Hash: " + hash);
    }

    public int getIndex() {
        return index;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public String getHash() {
        return hash;
    }

    public long getNonce() {
        return nonce;
    }

    public int getDifficulty() {
        return difficulty;
    }
}

/**
 * Simple Blockchain implementation.
 */
class Blockchain {

    private final List<Block> chain;
    private final List<Transaction> pendingTransactions;
    private final int difficulty;
    private final double miningReward;

    public Blockchain(int difficulty, double miningReward) {
        this.difficulty = difficulty;
        this.miningReward = miningReward;
        this.chain = new ArrayList<>();
        this.pendingTransactions = new ArrayList<>();

        // Create the genesis block
        Block genesisBlock = createGenesisBlock();
        genesisBlock.mineBlock();
        chain.add(genesisBlock);
    }

    private Block createGenesisBlock() {
        List<Transaction> genesisTxs = new ArrayList<>();
        genesisTxs.add(new Transaction("SYSTEM", "Genesis", 0.0));
        return new Block(0, genesisTxs, "0", difficulty);
    }

    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    /**
     * Adds a transaction to the list of pending transactions.
     */
    public void addTransaction(Transaction transaction) {
        pendingTransactions.add(transaction);
    }

    /**
     * Mines all pending transactions into a new block and rewards the miner.
     */
    public void minePendingTransactions(String minerAddress) {
        // Create new block with pending transactions
        Block newBlock = new Block(
                chain.size(),
                pendingTransactions,
                getLatestBlock().getHash(),
                difficulty
        );

        newBlock.mineBlock();
        chain.add(newBlock);

        // Clear pending transactions and add mining reward transaction
        pendingTransactions.clear();
        pendingTransactions.add(new Transaction("SYSTEM", minerAddress, miningReward));
    }

    /**
     * Verifies that the blockchain has not been tampered with.
     */
    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i - 1);

            // Recalculate the hash
            String recalculatedHash = current.calculateHash();
            if (!current.getHash().equals(recalculatedHash)) {
                System.out.println("Invalid block at index " + current.getIndex() + ": hash mismatch.");
                return false;
            }

            // Check previous hash pointer
            if (!current.getPreviousHash().equals(previous.getHash())) {
                System.out.println("Invalid block at index " + current.getIndex() + ": previous hash mismatch.");
                return false;
            }
        }
        return true;
    }

    public List<Block> getChain() {
        return new ArrayList<>(chain);
    }
}

/**
 * Utility class for cryptographic functions.
 */
class CryptoUtil {

    /**
     * Applies SHA-256 to a string and returns the result as a hex string.
     */
    public static String applySha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte hashByte : hashBytes) {
                String hex = Integer.toHexString(0xff & hashByte);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error while calculating SHA-256 hash", e);
        }
    }
}
