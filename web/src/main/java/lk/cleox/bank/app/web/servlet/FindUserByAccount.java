package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.model.Account;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.AccountService;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"USER"}))
@WebServlet("/user/findUserByAccount")
public class FindUserByAccount extends HttpServlet {

    @EJB
    private AccountService accountService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = ((Optional<User>) request.getSession().getAttribute("user")).orElse(null);
        if (user == null) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }

        String accountNumber = request.getParameter("accountNo");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (PrintWriter out = response.getWriter()) {
            Optional<Account> account = accountService.findByAccountNo(accountNumber);

            JsonObject json;
            if (account.isPresent()) {
                json = Json.createObjectBuilder()
                        .add("success", true)
                        .add("accountHolderName", account.get().getUser().getFirstName() + " " + account.get().getUser().getLastName())
                        .build();
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                json = Json.createObjectBuilder()
                        .add("success", false)
                        .add("message", "No user found with this account number")
                        .build();
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
            out.write(json.toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }
}
