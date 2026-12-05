import java.math.BigDecimal;
public class Transaction {
    private final String sender;
    private final String receiver;
    private final BigDecimal amount;
    public Transaction(String sender, String receiver,
                       BigDecimal amount) {

        if (sender == null || receiver == null ||
            sender.isBlank() || receiver.isBlank()) {
            throw new IllegalArgumentException(
                    "Sender and receiver are required"
            );
        }

        if (amount == null || amount.signum() <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be positive"
            );
        }
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
    }
 
    public String getSender() { //get sender
        return sender;
    }
    public String getReceiver() {
        return receiver;
    }
    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {

        return sender + " -> " + receiver
                + " : " + amount.stripTrailingZeros()
                             .toPlainString();
    }
}
