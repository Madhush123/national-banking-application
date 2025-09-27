package lk.cleox.bank.app.banking;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.*;
import lk.cleox.bank.app.core.Exception.InsufficientFundsException;
import lk.cleox.bank.app.core.mail.MonthlyStatementMail;
import lk.cleox.bank.app.core.model.*;
import lk.cleox.bank.app.core.provider.MailServiceProvider;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.MonthlyInterestService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Stateless
public class AccountServiceBean implements AccountService {

    @PersistenceContext
    private EntityManager em;

    @EJB
    private MonthlyInterestService monthlyInterestService;

    @Override
    public void openAccount(User user, Account account) {

        User managedUser = em.merge(user);
        account.setUser(managedUser);
        em.persist(account);

    }

    @Override
    public void updateAccount(Account account) {
        em.merge(account);
    }

    @Override
    public List<Account> findAllAccounts() {
        return em.createNamedQuery("Account.findAllAccounts", Account.class)
                .getResultList();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    public void creditToAccount(Integer accountNo, double amount) {
        Account account = findAccount(accountNo);
        account.setBalance(account.getBalance() + amount);
        em.merge(account);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    public void debitFromAccount(Integer accountNo, double amount){
        Account account = findAccount(accountNo);
        if (account.getBalance() < amount) {
            throw new InsufficientFundsException("Insufficient funds in account " + accountNo);
        }
        account.setBalance(account.getBalance() - amount);
        em.merge(account);
    }

    @Override
    public Optional<Account> findByAccountNo(String accountNo) {
        try {
            int number = Integer.parseInt(accountNo);
            return Optional.of(findAccount(number));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Transactions createTransaction(Integer fromAcc, Integer toAcc, double amount, String remark, String type, Date scheduleDate) {
        Account from = findAccount(fromAcc);
        Account to = findAccount(toAcc);
        Transactions transaction = new Transactions();
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setAmount(amount);
        transaction.setRemark(remark);
        transaction.setDate("SCHEDULED".equals(type) ? scheduleDate : new Date());
        transaction.setStatus("SCHEDULED".equals(type) ? TransactionStatus.PENDING : TransactionStatus.COMPLETED);
        em.persist(transaction);

        return transaction;
    }


    @Override
   @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public Transactions updateTransactionStatusById(Long transactionId, TransactionStatus status) {
        Transactions tx = em.find(Transactions.class, transactionId);
        if (tx != null) {
            tx.setStatus(status);
            em.merge(tx);
        }
        return tx;
    }


    @Override
    public List<Account> findAccountsByUserId(Long userId) {
        return em.createNamedQuery("Account.findByUserId", Account.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    private Account findAccount(Integer accNo) {
        return em.createNamedQuery("Account.findByAccountNo", Account.class)
                .setParameter("accountNo", accNo)
                .getSingleResult();
    }

    @Override
    public List<Transactions> findTransactionByAccountId(Long accountId) {
        return em.createNamedQuery("Transactions.findAllTransactionsByAccount", Transactions.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void markTransactionCancelled(Long transactionId) {
        Transactions transaction = em.find(Transactions.class, transactionId);
        if (transaction != null && transaction.getStatus() == TransactionStatus.PENDING) {
            transaction.setStatus(TransactionStatus.CANCELLED);
            em.merge(transaction);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void applyInterestToAllAccounts() {
        List<Account> allAccounts = findAllAccounts();
        MonthlyInterest monthlyInterest = monthlyInterestService.getMonthlyInterest();

        if (monthlyInterest != null) {

            if(monthlyInterest.getInterest()!=0){
                BigDecimal interest = BigDecimal.valueOf(monthlyInterest.getInterest() / 100);
                for (Account account : allAccounts) {
                    BigDecimal currentBalance = BigDecimal.valueOf(account.getBalance());
                    BigDecimal interestAmount = currentBalance.multiply(interest);

                    interestAmount = interestAmount.setScale(2, RoundingMode.HALF_UP);
                    System.out.println("interestAmount: " + interestAmount);

                    BigDecimal newBalance = currentBalance.add(interestAmount).setScale(2, RoundingMode.HALF_UP);

                    if (interestAmount.doubleValue() <= 0) continue;
                    account.setBalance(newBalance.doubleValue());
                    em.merge(account);

                    Transactions interestTx = new Transactions();
                    interestTx.setFromAccount(account);
                    interestTx.setToAccount(account);
                    interestTx.setAmount(interestAmount.doubleValue());
                    interestTx.setRemark("Monthly Interest "+monthlyInterest.getInterest()+"%");
                    interestTx.setDate(new java.util.Date());
                    interestTx.setStatus(TransactionStatus.COMPLETED);
                    em.persist(interestTx);

                    long id= account.getId();
                    String email=account.getUser().getEmail();
                    String name=account.getUser().getFirstName()+" "+account.getUser().getLastName();
                    int accountNo=account.getAccountNo();
                    double balance=account.getBalance();

                    sendMonthlyStatement(id,name,email,accountNo,balance);

                }

            }else{
                for (Account account : allAccounts) {
                    long id= account.getId();
                    String email=account.getUser().getEmail();
                    String name=account.getUser().getFirstName()+" "+account.getUser().getLastName();
                    int accountNo=account.getAccountNo();
                    double balance=account.getBalance();

                    sendMonthlyStatement(id,name,email,accountNo,balance);
                }
            }


        }

        System.out.println("Interest applied to " + allAccounts.size() + " accounts.");
    }

    private void sendMonthlyStatement(long id,String name,String email, int accountNo,double balance) {

        YearMonth currentYearMonth = YearMonth.now();
        Date date = Date.from(currentYearMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        SimpleDateFormat sdf = new SimpleDateFormat("MMM yyyy");
        String formattedMonth = sdf.format(date);

        LocalDate startDate = currentYearMonth.atDay(1);
        LocalDate endDate = currentYearMonth.atEndOfMonth();

        Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(endDate.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());

        List<Transactions> transactions = em.createNamedQuery("Transactions.findAllMonthlyTransactions", Transactions.class)
                .setParameter("accountId",id)
                .setParameter("startDate",start)
                .setParameter("endDate",end)
                .getResultList();

        MonthlyStatementMail mail=new MonthlyStatementMail(email,name,accountNo,balance,formattedMonth,transactions);
        MailServiceProvider.getInstance().sendMail(mail);

    }

}
