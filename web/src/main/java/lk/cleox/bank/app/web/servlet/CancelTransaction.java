package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.TransferService;
import java.io.IOException;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"USER"}))
@WebServlet("/user/cancelTransaction")
public class CancelTransaction extends HttpServlet {

    @EJB
    private AccountService accountService;

    @EJB
    private TransferService transferService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
        if (userOpt == null || userOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }

        try {
            Long transactionId = Long.parseLong(request.getParameter("transactionId"));

            accountService.markTransactionCancelled(transactionId);
            transferService.cancelScheduledTransaction(transactionId);

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=transactionHistory&success=Transaction cancelled.");
        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=transactionHistory&error=Something went wrong");
        }
    }
}
