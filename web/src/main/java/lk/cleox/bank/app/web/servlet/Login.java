package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.model.UserType;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.MonthlyInterestService;
import lk.cleox.bank.app.core.service.UserService;
import lk.cleox.bank.app.core.util.Encryption;
import java.io.IOException;
import java.util.Optional;


@WebServlet("/login")
public class Login extends HttpServlet {

    @Inject
    private SecurityContext securityContext;

    @EJB
    private UserService userService;

    @EJB
    private AccountService accountService;

    @EJB
    private MonthlyInterestService monthlyInterestService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try{
            String email = request.getParameter("email").trim();
            String password = request.getParameter("password").trim();

            System.out.println(email);

            Optional<User> user=userService.getUserByEmail(email);

            if(user.get().getStatus().equals(Status.INACTIVE)){
                response.sendRedirect(request.getContextPath() + "/index.jsp?error=Your account is not active.");
                return;
            }

            AuthenticationParameters parameters = AuthenticationParameters.withParams()
                    .credential(new UsernamePasswordCredential(email, Encryption.encrypt(password)));

            AuthenticationStatus status = securityContext.authenticate(request, response, parameters);

                    if (status == AuthenticationStatus.SUCCESS) {

                        request.getSession().setAttribute("user", user);

                        if(user.get().getUserType().equals(UserType.ADMIN)){
                            getServletContext().setAttribute("users",userService.findAllUsers());
                            getServletContext().setAttribute("accounts",accountService.findAllAccounts());
                            request.getSession().setAttribute("interest", monthlyInterestService.getMonthlyInterest());
                        }
                        response.sendRedirect(request.getContextPath() + "/dashboard.jsp");

                    }else  {
                        response.sendRedirect(request.getContextPath() + "/index.jsp?error=Invalid Email or Password!");

                    }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
