import java.math.BigDecimal;
import java.sql.Date;

public class Account {
    private int accountId;
    private String holder, email, type;
    private BigDecimal balance;
    private Date createdDate;

    public Account(String holder, String email, BigDecimal balance, String type, Date createdDate) {
        this.holder = holder; this.email = email; this.balance = balance; this.type = type; this.createdDate = createdDate;
    }
    public int getAccountId() { return accountId; }
    public void setAccountId(int id) { accountId = id; }
    public String getHolder() { return holder; }
    public String getEmail() { return email; }
    public BigDecimal getBalance() { return balance; }
    public String getType() { return type; }
    public Date getCreatedDate() { return createdDate; }
}
