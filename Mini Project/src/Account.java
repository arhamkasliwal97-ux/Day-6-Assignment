import java.math.BigDecimal;
import java.sql.Date;

public class Account {
    private int accountId;
    private String holder, email, type;
    private BigDecimal balance;
    private Date createdDate;

    public Account(int id, String holder, String email, BigDecimal balance, String type, Date date) {
        this.accountId=id; this.holder=holder; this.email=email; this.balance=balance; this.type=type; this.createdDate=date;
    }
    public Account(String holder, String email, BigDecimal balance, String type, Date date) {
        this(0, holder, email, balance, type, date);
    }
    public int getAccountId(){return accountId;}
    public String getHolder(){return holder;}
    public String getEmail(){return email;}
    public BigDecimal getBalance(){return balance;}
    public String getType(){return type;}
    public Date getCreatedDate(){return createdDate;}
}
