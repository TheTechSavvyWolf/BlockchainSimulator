import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Blockchain {

    private final List<Block> chain;
    private final List<Transaction> pendingTransactions;
    private final Map<String, BigDecimal> balances;

    public Blockchain() {

        chain = new ArrayList<>();
        pendingTransactions = new ArrayList<>();
        balances = new HashMap<>();

        // Initialize database
        DatabaseManager.initializeDatabase();

        
        initializeWallet("AP");// Load existing wallets or create new ones
        initializeWallet("ANS");
        initializeWallet("AK");

        
        List<Block> savedBlocks = DatabaseManager.loadBlocks();// Restore previously saved blockchain

        if (savedBlocks.isEmpty()) {

            // Create Genesis Block only if no blockchain exists
            Block genesisBlock = new Block(
                    0,
                    new ArrayList<Transaction>(),
                    "0"
            );

            chain.add(genesisBlock);

            // Save Genesis Block
            DatabaseManager.saveBlock(genesisBlock);

            System.out.println("New blockchain created!");

        } else {

            
            chain.addAll(savedBlocks);// Restore existing blockchain

            System.out.println("Existing blockchain restored!");
            System.out.println("Total blocks: " + chain.size());
        }
    }

    // Load wallet from database or initialize it
    private void initializeWallet(String walletName) {

        if (DatabaseManager.walletExists(walletName)) {

            double savedBalance =
                    DatabaseManager.loadBalance(walletName);

            balances.put(
                    walletName,
                    BigDecimal.valueOf(savedBalance)
            );

            System.out.println(
                    "Loaded wallet " + walletName +
                    " with balance: " + savedBalance
            );

        } else {

            BigDecimal initialBalance =
                    new BigDecimal("1000");

            balances.put(walletName, initialBalance);

            DatabaseManager.saveWallet(
                    walletName,
                    initialBalance.doubleValue()
            );

            System.out.println(
                    "Created wallet " + walletName +
                    " with balance: " + initialBalance
            );
        }
    }

    // Add transaction
    public boolean addTransaction(Transaction transaction) {

        String sender = transaction.getSender();
        String receiver = transaction.getReceiver();
        BigDecimal amount = transaction.getAmount();

        if (!balances.containsKey(sender)) {
            System.out.println("Sender wallet not found!");
            return false;
        }

        if (!balances.containsKey(receiver)) {
            System.out.println("Receiver wallet not found!");
            return false;
        }

        if (sender.equals(receiver)) {
            System.out.println(
                    "Sender and receiver cannot be the same!"
            );
            return false;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println(
                    "Amount must be greater than zero!"
            );
            return false;
        }

        BigDecimal availableBalance = balances.get(sender);

        // Check pending transactions
        for (Transaction pending : pendingTransactions) {

            if (pending.getSender().equals(sender)) {

                availableBalance = availableBalance.subtract(
                        pending.getAmount()
                );
            }
        }

        if (availableBalance.compareTo(amount) < 0) {
            System.out.println("Insufficient balance!");
            return false;
        }

        pendingTransactions.add(transaction);

        return true;
    }

    // Mine pending transactions
    public void minePendingTransactions() {

        if (pendingTransactions.isEmpty()) {
            System.out.println("No transactions to mine!");
            return;
        }

        // Update balances
        for (Transaction transaction : pendingTransactions) {

            String sender = transaction.getSender();
            String receiver = transaction.getReceiver();
            BigDecimal amount = transaction.getAmount();

            balances.put(
                    sender,
                    balances.get(sender).subtract(amount)
            );

            balances.put(
                    receiver,
                    balances.get(receiver).add(amount)
            );
        }

       
        Block previousBlock = chain.get(chain.size() - 1); // Get previous block

        
        int blockIndex = chain.size();// Determine new block index

        // Create new block
        Block newBlock = new Block(
                blockIndex,
                new ArrayList<>(pendingTransactions),
                previousBlock.getHash()
        );

        
        chain.add(newBlock);// Add block to blockchain

        
        DatabaseManager.saveBlock(newBlock);// Save block to database

        // Save transactions to database
        for (Transaction transaction : pendingTransactions) {

            DatabaseManager.saveTransaction(
                    transaction,
                    blockIndex
            );
        }

        // Save wallet balances to database
        for (Map.Entry<String, BigDecimal> entry
                : balances.entrySet()) {

            DatabaseManager.saveWallet(
                    entry.getKey(),
                    entry.getValue().doubleValue()
            );
        }

        
        pendingTransactions.clear();// Clear pending transactions

        System.out.println("Block mined successfully!");
        System.out.println("Block saved to database!");
        System.out.println("Transactions saved to database!");
        System.out.println("Wallet balances saved to database!");
    }

    // Validate blockchain
    public boolean isChainValid() {

        if (chain.isEmpty()) {
            return false;
        }

        // Validate every block's hash
        for (Block block : chain) {

            if (!block.getHash().equals(block.calculateHash())) {
                return false;
            }
        }

        // Validate block links
        for (int i = 1; i < chain.size(); i++) {

            Block currentBlock = chain.get(i);
            Block previousBlock = chain.get(i - 1);

            if (!currentBlock.getPreviousHash().equals(
                    previousBlock.getHash())) {

                return false;
            }

            if (currentBlock.getIndex() != i) {
                return false;
            }
        }

        
        Block genesisBlock = chain.get(0);// To Validate Genesis Block

        if (genesisBlock.getIndex() != 0) {
            return false;
        }

        return true;
    }

    // To Get wallet balances
    public Map<String, BigDecimal> getBalances() {
        return new HashMap<>(balances);
    }

    // To Get transaction history
    public List<Transaction> getTransactionHistory() {

        // Load mined transaction history from database
        List<Transaction> history =
                DatabaseManager.loadTransactions();

        
        history.addAll(pendingTransactions);// To Add currently pending transactions

        return history;
    }

    // Get blockchain
    public List<Block> getChain() {
        return new ArrayList<>(chain);
    }
}