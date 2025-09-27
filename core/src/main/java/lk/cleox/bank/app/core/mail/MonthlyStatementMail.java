package lk.cleox.bank.app.core.mail;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import lk.cleox.bank.app.core.model.Transactions;

import java.text.SimpleDateFormat;
import java.util.List;

public class MonthlyStatementMail extends Mailable {

    private String to;
    private String userName;
    private int accountNumber;
    private double balance;
    private String monthPeriod; // e.g., "July 2025"
    private List<Transactions> transactions;

    public MonthlyStatementMail(String to, String userName, int accountNumber, double balance, String monthPeriod, List<Transactions> transactions) {
        this.to = to;
        this.userName = userName;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.monthPeriod = monthPeriod;
        this.transactions = transactions;
    }

    @Override
    public void build(Message message) throws Exception {
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("Bank Statement - National Bank " + monthPeriod);

        StringBuilder rows = new StringBuilder();
        for (Transactions tx : transactions) {

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");


            boolean isCredit = tx.getToAccount().getAccountNo().equals(accountNumber);
            String bgColor = isCredit ? "#d4edda" : "#f8d7da"; // green/red


            int withAccountNo = isCredit
                    ? tx.getFromAccount().getAccountNo()
                    : tx.getToAccount().getAccountNo();

            rows.append("<tr style='border-bottom:1px solid #eee;'>");
            rows.append("<td style='background-color:").append(bgColor).append(";'>").append(sdf.format(tx.getDate())).append("</td>");
            rows.append("<td style='background-color:").append(bgColor).append(";'>").append(withAccountNo).append("</td>");
            rows.append("<td style='background-color:").append(bgColor).append(";'>").append(String.format("%.2f", tx.getAmount())).append("</td>");
            rows.append("<td style='background-color:").append(bgColor).append(";'>").append(tx.getRemark()).append("</td>");
            rows.append("<td style='background-color:").append(bgColor).append(";'>").append(tx.getStatus()).append("</td>");
            rows.append("</tr>");
        }

        String html =
                "<div style='font-family: Arial, sans-serif; background-color: #f7f9fc; padding: 30px;'>" +
                        "  <div style='max-width: 750px; margin: auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.05);'>" +
                        "    <h2 style='text-align:center; color: #2575fc;'>Monthly Bank Statement</h2>" +
                        "    <p>Dear <strong>" + userName + "</strong>,</p>" +
                        "    <p style='color: #555;'>Below is your account statement for the month of <strong>" + monthPeriod + "</strong>.</p>" +

                        "    <div style='margin: 20px 0;'>" +
                        "      <p><strong>Account Number:</strong> " + accountNumber + "</p>" +
                        "      <p><strong>Closing Balance:</strong> Rs. " + String.format("%.2f", balance) + "</p>" +
                        "    </div>" +

                        "    <table style='width:100%; border-collapse: collapse; margin-top: 20px; font-size: 14px;'>" +
                        "      <thead style='background-color: #2575fc;'>" +
                        "        <tr>" +
                        "          <th style='padding: 10px; text-align: left;'>Date</th>" +
                        "          <th style='padding: 10px; text-align: left;'>From/To Account</th>" +
                        "          <th style='padding: 10px; text-align: left;'>Amount (Rs.)</th>" +
                        "          <th style='padding: 10px; text-align: left;'>Description</th>" +
                        "          <th style='padding: 10px; text-align: left;'>Status</th>" +
                        "        </tr>" +
                        "      </thead>" +
                        "      <tbody>" + rows.toString() + "</tbody>" +
                        "    </table>" +

                        "    <p style='margin-top: 40px;'>Thank you for banking with <strong>National Bank</strong>.</p>" +
                        "    <p style='font-size: 12px; color: gray;'>This is an automated statement email. Please contact support if you see any discrepancies.</p>" +
                        "    <p style='text-align:center; font-size:14px; color:#aaa;margin-top: 40px;'>© 2025 National Bank. All rights reserved.</p>" +
                        "  </div>" +
                        "</div>";

        message.setContent(html, "text/html; charset=utf-8");
    }
}
