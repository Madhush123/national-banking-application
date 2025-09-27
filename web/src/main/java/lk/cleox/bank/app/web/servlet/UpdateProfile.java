package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.UserService;
import lk.cleox.bank.app.core.util.Encryption;
import java.io.IOException;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"ADMIN","USER"}))
@WebServlet("/updateProfile")
public class UpdateProfile extends HttpServlet {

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

            String fullName = request.getParameter("full_name");
            String[] nameParts = fullName.trim().split("\\s+");
            String firstName = nameParts.length > 0 ? nameParts[0] : "";
            String lastName = nameParts.length > 1 ? nameParts[1] : "";

            String newEmail = request.getParameter("email");
            String mobile = request.getParameter("mobile");
            String nic = request.getParameter("nic");
            String address1 = request.getParameter("address_line_1");
            String address2 = request.getParameter("address_line_2");
            String city = request.getParameter("city");
            String postalCode = request.getParameter("postal_code");
            String password = request.getParameter("password");
            String confirmPassword = request.getParameter("confirm_password");

            if (firstName.isEmpty() || lastName.isEmpty() || mobile.isEmpty() ||
                    newEmail.isEmpty() || nic.isEmpty()||address1.isEmpty()||address2.isEmpty()||city.isEmpty()||postalCode.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=profile&error=Please fill all fields correctly.");
                return;
            }

            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(newEmail);
            user.setContact(mobile);
            user.setNic(nic);
            user.setAddressLine1(address1);
            user.setAddressLine2(address2);
            user.setCity(city);
            user.setPostalCode(postalCode);

            if (password != null && !password.trim().isEmpty()&&confirmPassword != null && !confirmPassword.trim().isEmpty()) {

                if(password.equals(confirmPassword)){
                    String encrypt= Encryption.encrypt(password);
                    user.setPassword(encrypt);
                }else{
                    response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=profile&error=Passwords are do not match.");
                    return;
                }

            }

            userService.updateUser(user);

            request.getSession().setAttribute("user", Optional.of(user));
            response.sendRedirect(request.getContextPath() +"/dashboard.jsp?content=profile&success=Profile updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() +"/dashboard.jsp?content=profile&error=Email or Mobile Number or NIC Number already exists.");
        }
    }
}

