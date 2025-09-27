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
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.AccountService;
import lk.cleox.bank.app.core.service.UserService;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"ADMIN"}))
@WebServlet("/admin/userDetails")
public class UsersDetails extends HttpServlet {

    @EJB
    private UserService userService;

    @EJB
    private AccountService accountService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        User user1 = ((Optional<User>) request.getSession().getAttribute("user")).orElse(null);
        if (user1 == null) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }

        String userIdStr = request.getParameter("userId");
        System.out.println(userIdStr);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (
                PrintWriter out = response.getWriter()) {

           Optional<User> userOpt= userService.getUserById(Long.parseLong(userIdStr));

            if (userOpt.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                JsonObject json = Json.createObjectBuilder()
                        .add("success", false)
                        .add("message", "User not found")
                        .build();
                out.write(json.toString());
                return;
            }

            User user = userOpt.get();
            List<Account> accounts = accountService.findAccountsByUserId(user.getUserId());
            System.out.println("Accounts count: " + accounts.size());

            StringBuilder htmlRows = new StringBuilder();
            htmlRows.append("<option value='' disabled selected>").append("Choose an account").append("</option>");
            for (Account a : accounts) {
                htmlRows.append("<option value='").append(a.getAccountNo()).append("'>").append(a.getAccountNo()).append("</option>");
            }

            final String address = getString(user);

            JsonObject jsonResponse = Json.createObjectBuilder()
                    .add("success", true)
                    .add("id", user.getUserId())
                    .add("name", user.getFirstName()+" "+user.getLastName())
                    .add("email", user.getEmail())
                    .add("mobile", user.getContact()!=null?user.getContact():"")
                    .add("nic", user.getNic()!=null?user.getNic():"")
                    .add("address", address!=null?address:"")
                    .add("city", (user.getCity()!=null?user.getCity():""))
                    .add("postalCode", (user.getPostalCode()!=null?user.getPostalCode():""))
                    .add("status", (user.getStatus().equals(Status.ACTIVE)?"ACTIVE":"INACTIVE"))
                    .add("accountsHtml", htmlRows.toString())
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

    private String getString(User user) {
        String addressLine1= user.getAddressLine1()!=null? user.getAddressLine1():"";
        String addressLine2= user.getAddressLine2()!=null? user.getAddressLine2():"";
        String city= user.getCity()!=null? user.getCity():"";
        String address = "";
        if(!addressLine1.isEmpty() && !addressLine2.isEmpty() && !city.isEmpty()){
            address=addressLine1+","+addressLine2+","+city;
        }else if(addressLine1.isEmpty()&&addressLine2.isEmpty()) {
            address = "";
        } else if (city.isEmpty()) {
            address=addressLine1+","+addressLine2;
        } else if(addressLine1.isEmpty()) {
            address=addressLine2+","+city;
        } else if (addressLine2.isEmpty()) {
            address=addressLine1+","+city;
        }
        return address;
    }
}
