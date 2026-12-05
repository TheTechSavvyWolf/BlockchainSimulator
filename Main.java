
import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {
         DatabaseManager.initializeDatabase();

        Blockchain blockchain = new Blockchain();

        System.out.println("\n================================");
        System.out.println("     JAVA BLOCKCHAIN SIMULATOR");
        System.out.println("================================");

       
        blockchain.addTransaction(
                new Transaction("AP", "ANS", new BigDecimal("100")) // Transaction 1: AP sends 100 to ANS
        );

        
        blockchain.addTransaction(
                new Transaction("ANS", "AK", new BigDecimal("50"))// Transaction 2: ANS sends 50 to AK
        );

        
        blockchain.addTransaction(
                new Transaction("AK", "AP", new BigDecimal("25"))// Transaction 3: AK sends 25 to AP
        );

        
        blockchain.minePendingTransactions();// Mine first block

        
        blockchain.addTransaction(// Second round of transactions
                new Transaction("AP", "AK", new BigDecimal("75"))
        );

        blockchain.addTransaction(
                new Transaction("ANS", "AP", new BigDecimal("30"))
        );

        
        blockchain.minePendingTransactions();// Mine second block

        
        System.out.println("\n================================");// Display blockchain
        System.out.println("         BLOCKCHAIN DATA");
        System.out.println("================================");

        for (Block block : blockchain.getChain()) {

            System.out.println("\nBlock #" + block.getIndex());
            System.out.println("Previous Hash: " + block.getPreviousHash());
            System.out.println("Hash: " + block.getHash());
            System.out.println("Transactions: " + block.getTransactions());
        }

        
        System.out.println("\n================================");// Display wallet balances
        System.out.println("         WALLET BALANCES");
        System.out.println("================================");

        blockchain.getBalances().forEach((wallet, balance) ->
                System.out.println(wallet + ": " + balance + " coins")
        );

        
        System.out.println("\n================================");// Display complete transaction history
        System.out.println("      COMPLETE TRANSACTION HISTORY");
        System.out.println("================================");

        int count = 1;

        for (Transaction transaction : blockchain.getTransactionHistory()) {

            System.out.println(count + ". " + transaction);
            count++;
        }

        
        System.out.println("\n================================");// Validate blockchain
        System.out.println("          VALIDATION");
        System.out.println("================================");

        System.out.println(
                "Is blockchain valid? " + blockchain.isChainValid()
        );

        System.out.println("\n================================");
        System.out.println("          SIMULATION END");
        System.out.println("================================");
    }
}
