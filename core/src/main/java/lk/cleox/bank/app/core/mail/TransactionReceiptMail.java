package lk.cleox.bank.app.core.mail;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import lk.cleox.bank.app.core.model.TransactionStatus;

public class TransactionReceiptMail extends Mailable {
    private String to;
    private Long transactionId;
    private String senderName;
    private int senderAccount;
    private String receiverName;
    private int receiverAccount;
    private double amount;
    private String date;
    private TransactionStatus status;
    private String remark;

    public TransactionReceiptMail(String to, Long transactionId, String senderName, int senderAccount,
                                  String receiverName, int receiverAccount, double amount, String date,
                                  TransactionStatus status, String remark) {
        this.to = to;
        this.transactionId = transactionId;
        this.senderName = senderName;
        this.senderAccount = senderAccount;
        this.receiverName = receiverName;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.date = date;
        this.status = status;
        this.remark = remark;
    }

    @Override
    public void build(Message message) throws Exception {
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("Transaction Receipt - National Bank");

        String html = "<div style=\"font-family: 'Segoe UI', sans-serif; background-color: #f0f4f8; padding: 30px;\">" +
                "  <div style=\"max-width: 700px; margin: auto; background-color: #ffffff; border-radius: 10px; padding: 30px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);\">" +
                "    <h2 style=\"text-align: center; color: #2575fc;\">National Bank Transaction Receipt</h2>" +
                "    <p style=\"text-align: center; color: #555;\">Thank you for banking with <strong>National Bank</strong>. Below are the transaction details.</p>" +
                "    <div style=\"display: flex; justify-content: space-between; margin-top: 30px;\">" +


                "      <div style=\"width: 48%;\">" +
                "        <p>Transaction ID: <strong> " + transactionId + "</strong></p>" +
                "        <p>Sender Name: <strong> " + senderName + "</strong></p>" +
                "        <p>Source Account: <strong>" + senderAccount + "</strong></p>" +
                "        <p>Transaction Amount: <strong>Rs. " + String.format("%.2f", amount) + "</strong></p>" +
                "      </div>" +


                "      <div style=\"width: 48%;\">" +
                "        <p>Receiver Name: <strong>" + receiverName + "</strong></p>" +
                "        <p>Receiver Account: <strong>" + receiverAccount + "</strong></p>" +
                "        <p>Date & Time: <strong>" + date + "</strong></p>" +
                "        <p>Transaction Status: <strong>" + status + "</strong></p>" +
                "      </div>" +

                "    </div>" +
                "    <hr style=\"margin: 30px 0;\">" +
                "    <p>Description: <strong>" + remark + "</strong></p>" +
                "    <p style=\"text-align: center; font-size: 14px; color: #999; margin-top: 40px;\">&copy; 2025 National Bank. All rights reserved.</p>" +
                "  </div>" +
                "</div>";

        message.setContent(html, "text/html; charset=utf-8");
    }
}
