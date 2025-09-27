package lk.cleox.bank.app.core.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(name = "Account.findByAccountNo",
                query = "SELECT a FROM Account a WHERE a.accountNo=:accountNo"),
        @NamedQuery(name = "Account.findByUserId",
                query = "SELECT a FROM Account a WHERE a.user.id = :userId"),
        @NamedQuery(name = "Account.findAllAccounts",
                query = "SELECT a FROM Account a"),

})

@Cacheable(false)
//@org.hibernate.annotations.Cache(region = "account-cache",usage = CacheConcurrencyStrategy.READ_ONLY)
public class Account implements java.io.Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(name = "account_id",length = 45,nullable = false,unique = true)
    private Long id;

    @Column(unique = true, nullable = false,length = 45)
    private Integer accountNo;

    @Column(nullable = false,length = 45)
    private double balance;

    @Column(nullable = false,length = 45)
    @Enumerated(EnumType.STRING)
    private Status status=Status.INACTIVE;

    @Column(nullable = false,length = 45)
    @Enumerated(EnumType.STRING)
    private AccountType type;

    @Column(name = "created_date",nullable = false,length = 45)
    private Date createdDate=new Date();

    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @OneToMany(mappedBy = "fromAccount",fetch = FetchType.EAGER)
    private List<Transactions> sentTransactions=new ArrayList<>();

    @OneToMany(mappedBy = "toAccount",fetch = FetchType.EAGER)
    private List<Transactions> receivedTransactions=new ArrayList<>();

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(Integer accountNo) {
        this.accountNo = accountNo;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public List<Transactions> getSentTransactions() {
        return sentTransactions;
    }

    public void setSentTransactions(List<Transactions> sentTransactions) {
        this.sentTransactions = sentTransactions;
    }

    public List<Transactions> getReceivedTransactions() {
        return receivedTransactions;
    }

    public void setReceivedTransactions(List<Transactions> receivedTransactions) {
        this.receivedTransactions = receivedTransactions;
    }
}
