package lk.cleox.bank.app.core.service;

import jakarta.ejb.Remote;
import lk.cleox.bank.app.core.Exception.InsufficientFundsException;
import lk.cleox.bank.app.core.model.Account;
import lk.cleox.bank.app.core.model.TransactionStatus;
import lk.cleox.bank.app.core.model.Transactions;
import lk.cleox.bank.app.core.model.User;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Remote
public interface AccountService {
    void openAccount(User user,Account account);
    List<Account> findAllAccounts();
    void creditToAccount(Integer accountNo, double amount);
    void debitFromAccount(Integer accountNo, double amount);
    Optional<Account> findByAccountNo(String accountNo);
    Transactions createTransaction(Integer sourceAccountNo, Integer destinationAccountNo, double amount, String remark, String transactionType, Date scheduleDate );
    Transactions updateTransactionStatusById(Long transactionId, TransactionStatus status);
    List<Account> findAccountsByUserId(Long userId);
    List<Transactions> findTransactionByAccountId(Long accountId);
    void markTransactionCancelled(Long transactionId);
    void applyInterestToAllAccounts();
    void updateAccount(Account account);

}
