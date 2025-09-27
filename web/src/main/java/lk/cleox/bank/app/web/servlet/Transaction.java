package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import lk.cleox.bank.app.core.Exception.InsufficientFundsException;
import lk.cleox.bank.app.core.mail.TransactionConfirmationMail;
import lk.cleox.bank.app.core.model.*;
import lk.cleox.bank.app.core.provider.MailServiceProvider;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.TransferService;
import lk.cleox.bank.app.core.service.UserService;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"USER"}))
@WebServlet("/user/makeTransaction")
public class Transaction extends HttpServlet {

    @EJB
    private TransferService transferService;

    @EJB
    private AccountService accountService;

    @EJB
    private UserService userService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
        if (userOpt == null || userOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }

        int fromAccount;
        int toAccount;
        double amount;
        String transferType;
        String remark;
        String scheduleDateStr;
        String option;
        int code;
        Date scheduleDate = null;

        String email=userOpt.get().getEmail();

        try {
            option = request.getParameter("option");
            if(option.equals("otp")){
                fromAccount = Integer.parseInt(request.getParameter("fromAccount"));
                toAccount = Integer.parseInt(request.getParameter("toAccount"));
                amount = Double.parseDouble(request.getParameter("amount"));
                transferType = request.getParameter("transferType");
                remark = request.getParameter("remarks");
                scheduleDateStr = request.getParameter("scheduleDate");

                if (fromAccount == toAccount) {
                    response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Cannot transfer to the same account.");
                    return;
                }

                Optional<Account> fromAccOpt = accountService.findByAccountNo(String.valueOf(fromAccount));
                Optional<Account> toAccOpt = accountService.findByAccountNo(String.valueOf(toAccount));

                if (fromAccOpt.isEmpty() || toAccOpt.isEmpty()) {
                    response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Invalid account number");
                    return;
                }

                if (amount < 10) {
                    response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Minimum transfer amount is LKR 10");
                    return;
                }

                if (fromAccOpt.get().getBalance() < amount) {
                    response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Insufficient balance");
                    return;
                }

                if ("SCHEDULED".equals(transferType)) {

                    if (scheduleDateStr == null || scheduleDateStr.isEmpty()) {
                        response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Schedule date is required for scheduled transactions.");
                        return;
                    }

                    scheduleDate = new SimpleDateFormat("yyyy-MM-dd").parse(scheduleDateStr);
                    Date today = new Date();

                    if (!scheduleDate.after(today)) {
                        response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Schedule date must be in the future.");
                        return;
                    }

                    if(fromAccOpt.get().getStatus().equals(Status.INACTIVE)){
                        response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Your bank account is not active.");
                        return;
                    }

                    otpGenerate(request,response,fromAccount,toAccount,amount,transferType,remark,scheduleDate,email);


                } else {
                    if(fromAccOpt.get().getStatus().equals(Status.INACTIVE)){
                        response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Your bank account is not active.");
                        return;
                    }

                    otpGenerate(request,response,fromAccount,toAccount,amount,transferType,remark,scheduleDate,email);

                }

            }else{
                code=Integer.parseInt(request.getParameter("code"));
               TransactionInfo transactionInfo=(TransactionInfo) request.getSession().getAttribute("transactionInfo");

               if(code==(transactionInfo.getOtpCode())){
                   fromAccount= transactionInfo.getFromAccount();
                   toAccount= transactionInfo.getToAccount();
                   amount= transactionInfo.getAmount();
                   transferType= transactionInfo.getTransferType();
                   remark=transactionInfo.getRemark();
                   scheduleDate=transactionInfo.getScheduleDate();
                   if("SCHEDULED".equals(transferType)){

                       transferService.scheduleTransfer(fromAccount, toAccount, amount, remark, scheduleDate);
                       response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&success=Transaction Scheduled Successfully!");
                   }else{

                      transferService.transferAmount(fromAccount, toAccount, amount, remark, "IMMEDIATE",scheduleDate);
                       response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&success=Transaction Completed Successfully!");

                       Optional<User> optUser= userService.getUserByEmail(email);
                       request.getSession().setAttribute("user", optUser);
                   }

                   request.getSession().removeAttribute("transactionInfo");

               }else{
                   response.sendRedirect(request.getContextPath() + "/user/verifyTransaction.jsp?error=Invalid verification code.");
               }

            }

        }catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=makeTransaction&error=Transaction failed ");
        }
    }

    private void otpGenerate(HttpServletRequest request,HttpServletResponse response,int fromAccount,int toAccount,double amount,String transferType,String remark,Date scheduleDate,String email) throws ServletException, IOException {

        String verificationCode = String.format("%04d", (int)(Math.random() * 10000));

        TransactionInfo transactionInfo = new TransactionInfo();
        transactionInfo.setFromAccount(fromAccount);
        transactionInfo.setToAccount(toAccount);
        transactionInfo.setAmount(amount);
        transactionInfo.setTransferType(transferType);
        transactionInfo.setRemark(remark);
        transactionInfo.setScheduleDate(scheduleDate);
        transactionInfo.setOtpCode(Integer.parseInt(verificationCode));

        request.getSession().setAttribute("transactionInfo", transactionInfo);

        TransactionConfirmationMail mail=new TransactionConfirmationMail(email,verificationCode);
        MailServiceProvider.getInstance().sendMail(mail);

        response.sendRedirect(request.getContextPath() + "/user/verifyTransaction.jsp");


    }
}
