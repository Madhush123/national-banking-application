package lk.cleox.bank.app.core.mail;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;

public class TransactionConfirmationMail extends Mailable {
    private final String to;
    private final String verificationCode;

    public TransactionConfirmationMail(String to, String verificationCode) {
        this.to = to;
        this.verificationCode = verificationCode;
    }

    @Override
    public void build(Message message) throws Exception {
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("Transaction Confirmation Code - National Bank");

        String html = "  <div style=\"font-family: 'Segoe UI', sans-serif; background-color: #f5f7fa; padding: 30px;\">\n" +
                "            <div style=\"max-width: 600px; margin: auto; background-color: #ffffff; border-radius: 10px; padding: 30px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);\">\n" +
                "                <h2 style=\"color: #2575fc; text-align: center;\">Welcome to National Bank</h2>\n" +
                "                <p style=\"font-size: 16px; color: #333;\">Dear Customer,</p>\n" +
                "                <p style=\"font-size: 16px; color: #333;\">\n" +
                "                     Thank you for making transaction with <strong>National Bank</strong>.\n" +
                "                            To complete your transaction, please use the following 4-digit verification code:\n" +
                "                </p>\n" +
                "                <div style=\"text-align: center; margin: 30px 0;\">\n" +
                "                    <span style=\"display: inline-flex; align-items: center; justify-content: center; background-color: #2575fc; color: #ffffff; font-size: 24px; letter-spacing: 5px; padding: 12px 12px; border-radius: 8px; font-weight:bold; min-width: 160px; height: 50px;\">\n" +
                "                        " + verificationCode + "\n" +
                "                    </span>\n" +
                "                </div>\n" +
                "                <p style=\"font-size: 14px; color: #777;\">\n" +
                "                    This code is valid for a limited time. Please do not share it with anyone. If you didn’t request this code, you can safely ignore this email.\n" +
                "                </p>\n" +
                "                <p style=\"font-size: 14px; color: #999; text-align: center; margin-top: 40px;\">&copy; 2025 National Bank. All Rights Reserved.</p>\n" +
                "            </div>\n" +
                "        </div>";

        message.setContent(html, "text/html; charset=utf-8");
    }
}
