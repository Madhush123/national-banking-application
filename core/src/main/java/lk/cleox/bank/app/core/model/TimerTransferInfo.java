package lk.cleox.bank.app.core.model;

import java.io.Serializable;

public class TimerTransferInfo implements Serializable {
    private Long transactionId;
    private Integer fromAccount;
    private Integer toAccount;
    private double amount;
    private String remark;

    public TimerTransferInfo(Long transactionId, Integer fromAccount, Integer toAccount, double amount, String remark) {
        this.transactionId = transactionId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.remark = remark;
    }

    public Long getTransactionId() { return transactionId; }
    public Integer getFromAccount() { return fromAccount; }
    public Integer getToAccount() { return toAccount; }
    public double getAmount() { return amount; }
    public String getRemark() { return remark; }
}

