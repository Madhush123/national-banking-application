package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.mail.VerificationMail;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.provider.MailServiceProvider;
import lk.cleox.bank.app.core.service.UserService;

import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

@WebServlet("/resend")
public class Resend extends HttpServlet {

    @EJB
    private UserService userService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {

            String id = request.getParameter("id");
            byte[] bytes = Base64.getDecoder().decode(id);
            String email = new String(bytes);

            String verificationCode = String.format("%04d", (int) (Math.random() * 10000));
            Optional<User> user = userService.getUserByEmail(email);
            if (user.isPresent()) {
                user.get().setVerificationCode(verificationCode);
                userService.updateUser(user.get());

                VerificationMail mail = new VerificationMail(email, verificationCode);
                MailServiceProvider.getInstance().sendMail(mail);

                response.sendRedirect(request.getContextPath() + "/verify.jsp?success=New verification code sent your email.&id=" + id);

            } else {
                response.sendRedirect(request.getContextPath() + "verify.jsp?error=User not found.&id=" + id);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
