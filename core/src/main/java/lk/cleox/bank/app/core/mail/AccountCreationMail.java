package lk.cleox.bank.app.core.mail;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;

public class AccountCreationMail extends Mailable {

    private final String to;
    private final int accountNo;
    private final Double initialAmount;

    public AccountCreationMail(String to, int accountNo, Double initialAmount) {
        this.to = to;
        this.accountNo = accountNo;
        this.initialAmount = initialAmount;
    }

    @Override
    public void build(Message message) throws Exception {
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("Account Creation Mail - National Bank-");

        String html = "  <div style=\"font-family: 'Segoe UI', sans-serif; background-color: #f5f7fa; padding: 30px;\">\n" +
                "            <div style=\"max-width: 600px; margin: auto; background-color: #ffffff; border-radius: 10px; padding: 30px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);\">\n" +
                "                <h2 style=\"color: #2575fc; text-align: center;\">Welcome to National Bank</h2>\n" +
                "                <p style=\"font-size: 16px; color: #333;\">Dear Customer,</p>\n" +
                "                <p style=\"font-size: 16px; color: #333;\">\n" +
                "                    Your new bank account has been successfully created! Your account number is:\n" +
                "                </p>\n" +
                "                <div style=\"text-align: center; margin: 30px 0;\">\n" +
                "                    <span style=\"display: inline-flex; align-items: center; justify-content: center; background-color: #2575fc; color: #ffffff; font-size: 24px; letter-spacing: 3px; padding: 12px 20px; border-radius: 8px; font-weight:bold; min-width: 240px; height: 50px;\">\n" +
                "                        " + accountNo + "\n" +
                "                    </span>\n" +
                "                </div>\n" +
                "                <p style=\"font-size: 14px; color: #777;\">\n" +
                "                    Please keep this number safe.Please deposit your Initial Amount of "+initialAmount +" to this Account Number to activate your account.\n" +
                "                </p>\n" +
                "                <p style=\"font-size: 14px; color: #999; text-align: center; margin-top: 40px;\">&copy; 2025 National Bank. All Rights Reserved.</p>\n" +
                "            </div>\n" +
                "        </div>";

        message.setContent(html, "text/html; charset=utf-8");
    }
}
