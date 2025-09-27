package lk.cleox.bank.app.core.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "transactions")
@NamedQueries({
        @NamedQuery(name = "Transactions.findTransaction",
                query = "SELECT t FROM Transactions t WHERE t.fromAccount.accountNo = :fromAcc AND t.toAccount.accountNo = :toAcc AND t.amount = :amount AND t.status = :pending ORDER BY t.date DESC"),
        @NamedQuery(name = "Transactions.findAllTransactionsByAccount",
                query = "SELECT t FROM Transactions t WHERE t.fromAccount.id= :accountId OR t.toAccount.id=:accountId ORDER BY t.id DESC" ),
        @NamedQuery(name = "Transactions.findAllMonthlyTransactions",
                query = "SELECT t FROM Transactions t WHERE t.fromAccount.id= :accountId OR t.toAccount.id=:accountId AND t.date BETWEEN :startDate AND :endDate ORDER BY t.id DESC" ),
})

@Cacheable(false)
public class Transactions implements java.io.Serializable {

    @Id
    @Column(name = "transaction_id",length = 45,nullable = false,unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @ManyToOne
    @JoinColumn(name = "from_account_id",nullable = false)
    private Account fromAccount;

    @ManyToOne
    @JoinColumn(name = "to_account_id",nullable = false)
    private Account toAccount;

    @Column(nullable = false,length = 45)
    private Double amount;

    @Column(length = 100)
    private String remark;

    @Column(nullable = false,length = 45)
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(nullable = false ,length = 45)
    private Date date;

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Account getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(Account fromAccount) {
        this.fromAccount = fromAccount;
    }

    public Account getToAccount() {
        return toAccount;
    }

    public void setToAccount(Account toAccount) {
        this.toAccount = toAccount;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
}
