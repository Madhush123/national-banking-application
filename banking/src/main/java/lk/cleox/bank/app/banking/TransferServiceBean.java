package lk.cleox.bank.app.banking;

import jakarta.annotation.Resource;
import jakarta.ejb.*;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.EntityManager;
import jakarta.transaction.UserTransaction;
import lk.cleox.bank.app.core.Exception.InsufficientFundsException;
import lk.cleox.bank.app.core.mail.TransactionReceiptMail;
import lk.cleox.bank.app.core.model.TransactionStatus;
import lk.cleox.bank.app.core.model.Transactions;
import lk.cleox.bank.app.core.provider.MailServiceProvider;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.TransferService;
import lk.cleox.bank.app.core.model.TimerTransferInfo;
import jakarta.ejb.TimerService;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

@Stateless
@TransactionManagement(TransactionManagementType.CONTAINER)
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class TransferServiceBean implements TransferService {

    @EJB
    private AccountService accountService;

    @PersistenceContext
    private EntityManager em;

    @Resource
    private TimerService timerService;

    @Override
    public void transferAmount(Integer fromAccount, Integer toAccount, double amount, String remark, String transactionType,Date scheduleDate){
        accountService.debitFromAccount(fromAccount, amount);
        accountService.creditToAccount(toAccount, amount);
        Transactions transaction=  accountService.createTransaction(fromAccount, toAccount, amount, remark, "IMMEDIATE",scheduleDate);
        sendTransactionReceipt(transaction);
    }

    @Override
    public void scheduleTransfer(Integer fromAccount, Integer toAccount, double amount, String remark, Date scheduleDate) {

        scheduleDate = new Date(scheduleDate.getTime() + new Random().nextInt(500));
        Transactions tx=accountService.createTransaction(fromAccount, toAccount, amount, remark, "SCHEDULED", scheduleDate);

        TimerTransferInfo info = new TimerTransferInfo(
                tx.getTransactionId(), fromAccount, toAccount, amount, remark
        );

        TimerConfig config = new TimerConfig(info, true);

      /* ScheduleExpression se=new ScheduleExpression();
        se.hour("17");
        se.minute("27");
        se.second("00");
        timerService.createCalendarTimer(se, config);*/ //testing

       timerService.createSingleActionTimer(scheduleDate, config);

    }


    public void cancelScheduledTransaction(Long transactionId) {
        for (Timer timer : timerService.getAllTimers()) {
            Object info = timer.getInfo();
            if (info instanceof TimerTransferInfo) {
                TimerTransferInfo timerInfo = (TimerTransferInfo) info;
                if (transactionId.equals(timerInfo.getTransactionId())) {
                    timer.cancel();
                    System.out.println("Timer cancelled");
                }
            }
        }
    }

    @Timeout
    public void handleScheduledTransfer(Timer timer) {
        TimerTransferInfo info = (TimerTransferInfo) timer.getInfo();

        try {
            accountService.debitFromAccount(info.getFromAccount(), info.getAmount());
            accountService.creditToAccount(info.getToAccount(), info.getAmount());
            Transactions transaction=accountService.updateTransactionStatusById(info.getTransactionId(), TransactionStatus.COMPLETED);
            sendTransactionReceipt(transaction);

        }catch(InsufficientFundsException e) {
            accountService.updateTransactionStatusById(info.getTransactionId(), TransactionStatus.CANCELLED);
        } catch (Exception e) {
            accountService.updateTransactionStatusById(info.getTransactionId(), TransactionStatus.CANCELLED);
        }
    }

    private void sendTransactionReceipt(Transactions transaction) {
        Date date=transaction.getDate();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        TransactionReceiptMail mail=new TransactionReceiptMail(
                transaction.getFromAccount().getUser().getEmail(),
                transaction.getTransactionId(),
                transaction.getFromAccount().getUser().getFirstName()+" "+transaction.getFromAccount().getUser().getLastName(),
                transaction.getFromAccount().getAccountNo(),
                transaction.getToAccount().getUser().getFirstName()+" "+transaction.getToAccount().getUser().getLastName(),
                transaction.getToAccount().getAccountNo(),
                transaction.getAmount(),
                sdf.format(date),
                transaction.getStatus(),
                transaction.getRemark()
        );
        MailServiceProvider.getInstance().sendMail(mail);
    }

}

