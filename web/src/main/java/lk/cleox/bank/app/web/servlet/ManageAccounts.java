package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.model.Account;
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.AccountService;
import java.io.IOException;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"ADMIN"}))
@WebServlet("/admin/manageAccounts")
public class ManageAccounts extends HttpServlet {
    @EJB
    private AccountService accountService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");

        if (userOpt == null || userOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath()+"/index.jsp");
            return;
        }

        String accountNo = request.getParameter("accountNo");

        try {
            Optional<Account> account= accountService.findByAccountNo(String.valueOf(accountNo));
            if(account.isPresent()) {
                if(account.get().getStatus().equals(Status.ACTIVE)) {
                    account.get().setStatus(Status.INACTIVE);

                }else{
                    account.get().setStatus(Status.ACTIVE);

                }
                accountService.updateAccount(account.get());
            }

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=usersAndAccounts&success="+account.get().getUser().getFirstName()+" "+account.get().getUser().getLastName()+"'s "+accountNo+" account is "+account.get().getStatus());
        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=usersAndAccounts&error=Something went wrong");
        }
    }
}
