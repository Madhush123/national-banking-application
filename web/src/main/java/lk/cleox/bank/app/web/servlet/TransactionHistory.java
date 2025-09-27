package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import lk.cleox.bank.app.core.model.*;
import lk.cleox.bank.app.core.service.AccountService;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"ADMIN","USER"}))
@WebServlet("/transactionHistory")
public class TransactionHistory extends HttpServlet {

    @EJB
    private AccountService accountService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
        if (userOpt == null ) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }
        String accountNo = request.getParameter("accountNo");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (PrintWriter out = response.getWriter()) {
            Optional<Account> accountOpt = accountService.findByAccountNo(accountNo);

            if (accountOpt.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                JsonObject json = Json.createObjectBuilder()
                        .add("success", false)
                        .add("message", "Account not found")
                        .build();
                out.write(json.toString());
                return;
            }

            Account account = accountOpt.get();
            List<Transactions> transactions = accountService.findTransactionByAccountId(account.getId());

            StringBuilder htmlRows = new StringBuilder();

            for (Transactions t : transactions) {
                boolean isCredit = t.getToAccount().getAccountNo().equals(account.getAccountNo());
                String bgColor = isCredit ? "#d4edda" : "#f8d7da"; // green/red
                String status = t.getStatus().toString();

                String amountStr = (isCredit ? "+" : "-") + String.format("%.2f", t.getAmount());


                int withAccountNo = isCredit
                        ? t.getFromAccount().getAccountNo()
                        : t.getToAccount().getAccountNo();

                htmlRows.append("<tr>");
                htmlRows.append("<td style='background-color:").append(bgColor).append(";'>")
                        .append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(t.getDate())).append("</td>");
                htmlRows.append("<td style='background-color:").append(bgColor).append(";'>")
                        .append(withAccountNo).append("</td>");
                htmlRows.append("<td style='background-color:").append(bgColor).append(";'>")
                        .append(amountStr).append("</td>");
                htmlRows.append("<td style='background-color:").append(bgColor).append(";'>")
                        .append(t.getRemark() == null ? "" : t.getRemark()).append("</td>");
                htmlRows.append("<td style='background-color:").append(bgColor).append(";'>")
                        .append(status).append("</td>");


                if(userOpt.get().getUserType().equals(UserType.USER)) {
                    htmlRows.append("<td style='background-color:").append(bgColor).append(";'>");
                    if (t.getStatus() == TransactionStatus.PENDING && !isCredit) {
                        String contextPath = request.getContextPath();
                        htmlRows.append("<form method='POST' action='").append(contextPath).append("/user/cancelTransaction' style='margin:0;'>")
                                .append("<input type='hidden' name='transactionId' value='").append(t.getTransactionId()).append("'>")
                                .append("<button type='submit' class='btn btn-danger btn-sm'>Cancel</button>")
                                .append("</form>");
                    } else {
                        htmlRows.append("-");
                    }
                }
                htmlRows.append("</td></tr>");
            }

            JsonObject jsonResponse = Json.createObjectBuilder()
                    .add("success", true)
                    .add("balance",String.format("%.2f", account.getBalance()))
                    .add("status",account.getStatus().equals(Status.ACTIVE) ? "ACTIVE" : "INACTIVE")
                    .add("transactionsHtml", htmlRows.toString())
                    .build();

            out.write(jsonResponse.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject json = Json.createObjectBuilder()
                    .add("success", false)
                    .add("message", "Server error")
                    .build();
            response.getWriter().write(json.toString());
        }
    }
}

