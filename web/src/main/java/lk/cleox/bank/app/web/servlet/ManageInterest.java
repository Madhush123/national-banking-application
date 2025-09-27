package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.HttpConstraint;
import jakarta.servlet.annotation.ServletSecurity;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.model.MonthlyInterest;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.MonthlyInterestService;
import java.io.IOException;
import java.util.Date;
import java.util.Optional;

@ServletSecurity(@HttpConstraint(rolesAllowed = {"ADMIN"}))
@WebServlet("/admin/manageInterest")
public class ManageInterest extends HttpServlet {

    @EJB
    private MonthlyInterestService monthlyInterestService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
        if (userOpt == null || userOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath()+"/index.jsp");
            return;
        }

        try {
            System.out.println(request.getParameter("newInterest"));
            double newInterest= Double.parseDouble(request.getParameter("newInterest"));

            MonthlyInterest interest= monthlyInterestService.getMonthlyInterest();
            if(interest!=null) {
            interest.setInterest(newInterest);
            interest.setDate(new Date());
            monthlyInterestService.updateMonthlyInterest(interest);
                request.getSession().setAttribute("interest", monthlyInterestService.getMonthlyInterest());
            }

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=manageInterest&success=Monthly Interest Updated.");
        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?content=manageInterest&error=Something went wrong");
        }
    }
}
