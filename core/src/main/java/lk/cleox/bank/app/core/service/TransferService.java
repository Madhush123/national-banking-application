package lk.cleox.bank.app.core.service;

import jakarta.ejb.Remote;
import lk.cleox.bank.app.core.Exception.InsufficientFundsException;

import java.util.Date;

@Remote
public interface TransferService {
    void transferAmount(Integer sourceAccountNo, Integer destinationAccountNo, double amount,String remark,String transactionType,Date scheduleDate);
    void scheduleTransfer(Integer fromAccount, Integer toAccount, double amount, String remark, Date scheduleDate);
    void cancelScheduledTransaction(Long transactionId);
}
