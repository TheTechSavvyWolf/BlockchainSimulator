import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:blockchain.db";

    // Connect to SQLite database
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Create tables
    public static void initializeDatabase() {

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            // Wallets table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS wallets (" +
                "wallet_name TEXT PRIMARY KEY, " +
                "balance REAL NOT NULL DEFAULT 0)"
            );

            // Transactions table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "sender TEXT NOT NULL, " +
                "receiver TEXT NOT NULL, " +
                "amount TEXT NOT NULL, " +
                "timestamp TEXT, " +
                "block_index INTEGER)"
            );

            // Blocks table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS blocks (" +
                "block_index INTEGER PRIMARY KEY, " +
                "previous_hash TEXT, " +
                "hash TEXT, " +
                "timestamp INTEGER, " +
                "nonce INTEGER DEFAULT 0)"
            );

            // Database migrations
            try {
                stmt.executeUpdate(
                    "ALTER TABLE transactions " +
                    "ADD COLUMN block_index INTEGER"
                );
            } catch (SQLException e) {
                // Column already exists
            }

            try {
                stmt.executeUpdate(
                    "ALTER TABLE blocks ADD COLUMN nonce INTEGER DEFAULT 0"
                );
            } catch (SQLException e) {
                // Column already exists
            }

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Save or update wallet balance
    public static void saveWallet(String walletName, double balance) {

        String sql =
            "INSERT INTO wallets(wallet_name, balance) VALUES(?, ?) " +
            "ON CONFLICT(wallet_name) DO UPDATE SET balance = excluded.balance";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, walletName);
            pstmt.setDouble(2, balance);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Load wallet balance
    public static double loadBalance(String walletName) {

        String sql =
            "SELECT balance FROM wallets WHERE wallet_name = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, walletName);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("balance");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 1000.0;
    }

    // Check whether wallet exists
    public static boolean walletExists(String walletName) {

        String sql =
            "SELECT 1 FROM wallets WHERE wallet_name = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, walletName);

            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Save transaction
    public static void saveTransaction(Transaction tx, int blockIndex) {

        String sql =
            "INSERT INTO transactions " +
            "(sender, receiver, amount, timestamp, block_index) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tx.getSender());
            pstmt.setString(2, tx.getReceiver());
            pstmt.setString(
                3,
                tx.getAmount().toPlainString()
            );

            pstmt.setString(
                4,
                java.time.LocalDateTime.now().toString()
            );
            pstmt.setInt(5, blockIndex);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Load transaction history
    public static List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql =
            "SELECT sender, receiver, amount " +
            "FROM transactions ORDER BY id ASC";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Transaction tx = new Transaction(
                    rs.getString("sender"),
                    rs.getString("receiver"),
                    new BigDecimal(rs.getString("amount"))
                );
                transactions.add(tx);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    // Save a complete block
    public static void saveBlock(Block block) {
        String sql =
            "INSERT OR REPLACE INTO blocks " +
            "(block_index, previous_hash, hash, timestamp, nonce) " +
            "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, block.getIndex());
            pstmt.setString(2, block.getPreviousHash());
            pstmt.setString(3, block.getHash());
            pstmt.setLong(4, block.getTimestamp());
            pstmt.setInt(5, block.getNonce());
            pstmt.executeUpdate();
            System.out.println(
                "Block " + block.getIndex() + " saved to database."
            );

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Load complete blockchain from database
    public static List<Block> loadBlocks() {
        List<Block> blocks = new ArrayList<>();
        String blockSQL =
            "SELECT * FROM blocks ORDER BY block_index ASC";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(blockSQL)) {
            while (rs.next()) {
                int blockIndex = rs.getInt("block_index");
                long timestamp = rs.getLong("timestamp");
                String previousHash =
                    rs.getString("previous_hash");

                String hash =
                    rs.getString("hash");
                int nonce =
                    rs.getInt("nonce");

                // Load transactions belonging to this block
                List<Transaction> blockTransactions =
                    new ArrayList<>();
                String transactionSQL =
                    "SELECT sender, receiver, amount " +
                    "FROM transactions " +
                    "WHERE block_index = ? ORDER BY id ASC";
                try (PreparedStatement pstmt =
                         conn.prepareStatement(transactionSQL)) {
                    pstmt.setInt(1, blockIndex);
                    ResultSet transactionRS =
                        pstmt.executeQuery();
                    while (transactionRS.next()) {
                        Transaction tx = new Transaction(
                            transactionRS.getString("sender"),
                            transactionRS.getString("receiver"),
                            new BigDecimal(
                                transactionRS.getString("amount")
                            )
                        );

                        blockTransactions.add(tx);
                    }
                }

                // Restore block without generating a new hash
                Block block = new Block(
                    blockIndex,
                    timestamp,
                    blockTransactions,
                    previousHash,
                    nonce,
                    hash
                );
                blocks.add(block);
            }
            System.out.println(
                "Loaded " + blocks.size() + " blocks from database."
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return blocks;
    }
}