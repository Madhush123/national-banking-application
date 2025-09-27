package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.UserService;
import java.io.IOException;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"ADMIN"}))
@WebServlet("/admin/manageUsers")
public class ManageUsers extends HttpServlet {

    @EJB
    private UserService userService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
        if (userOpt == null || userOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() +"/index.jsp");
            return;
        }

        String email = request.getParameter("email");

        try {

           Optional<User> user= userService.getUserByEmail(email);
           if(user.isPresent()) {
             if(user.get().getStatus().equals(Status.ACTIVE)) {
                 user.get().setStatus(Status.INACTIVE);
             }else{
                 user.get().setStatus(Status.ACTIVE);
             }
             userService.updateUser(user.get());
           }

           response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=usersAndAccounts&success="+user.get().getFirstName()+" "+user.get().getLastName()+" is "+user.get().getStatus());
        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=usersAndAccounts&error=Something went wrong");
        }
    }
}
