package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.mail.AccountCreationMail;
import lk.cleox.bank.app.core.model.Account;
import lk.cleox.bank.app.core.model.AccountType;
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.provider.MailServiceProvider;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.UserService;
import java.io.IOException;
import java.util.Date;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"USER"}))
@WebServlet("/user/createAccount")
public class CreateAccount extends HttpServlet {

    @EJB
    private AccountService accountService;

    @EJB
    private UserService userService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = ((Optional<User>) request.getSession().getAttribute("user")).orElse(null);
        if (user == null) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }

        try {
            String email=user.getEmail();

            String accountTypeStr = request.getParameter("account_type");
            double initialDeposit = Double.parseDouble(request.getParameter("initialDeposit"));
            String nic = request.getParameter("nic");
            String address1 = request.getParameter("address_line_1");
            String address2 = request.getParameter("address_line_2");
            String city = request.getParameter("city");
            String postalCode = request.getParameter("postal_code");

            user.setNic(nic);
            user.setAddressLine1(address1);
            user.setAddressLine2(address2);
            user.setCity(city);
            user.setPostalCode(postalCode);

            int accountNo = 10000000 + (int)(Math.random() * 90000000);

            Account account = new Account();
            account.setAccountNo(accountNo);
            account.setBalance(initialDeposit);
            account.setStatus(Status.INACTIVE);
            account.setType(AccountType.valueOf(accountTypeStr));
            account.setCreatedDate(new Date());

            accountService.openAccount(user, account);

            AccountCreationMail mail=new AccountCreationMail(email,accountNo,initialDeposit);
            MailServiceProvider.getInstance().sendMail(mail);

            request.getSession().setAttribute("user", userService.getUserByEmail(email));
            getServletContext().setAttribute("accounts", accountService.findAllAccounts());

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=createAccount&success=Account successfully created.");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=createAccount&error=Mobile Number or NIC Number already exists.");
        }
    }
}
