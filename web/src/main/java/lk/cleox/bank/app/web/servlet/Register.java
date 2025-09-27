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
import lk.cleox.bank.app.core.util.Encryption;
import lk.cleox.bank.app.core.util.Validations;

import java.io.IOException;
import java.util.Base64;

@WebServlet("/register")
public class Register extends HttpServlet {

    @EJB
    private UserService userService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try{
        String firstName = request.getParameter("firstName").trim();
        String lastName = request.getParameter("lastName").trim();
        String mobile = request.getParameter("mobile").trim();
        String email = request.getParameter("email").trim();
        String password = request.getParameter("password").trim();
        String confirmPassword = request.getParameter("confirmPassword").trim();


            if (firstName.isEmpty() || lastName.isEmpty() || mobile.isEmpty() ||
                    email.isEmpty() || password.isEmpty() ||confirmPassword.isEmpty()) {
                response.sendRedirect(request.getContextPath() +"/register.jsp?error=Please fill all fields correctly.");
                return;
            }

            if(!Validations.isMobileNumberValid(mobile)) {
                response.sendRedirect(request.getContextPath() +"/register.jsp?error=Please enter a valid Mobile Number.");
                return;
            }

            if(!Validations.isEmailValid(email)) {
                response.sendRedirect(request.getContextPath() +"/register.jsp?error=Please enter a valid Email.");
                return;
            }

            if(!Validations.isPasswordValid(password)) {
                response.sendRedirect(request.getContextPath() +"/register.jsp?error=Password must include at least 8 characters with one Uppercase Letter,Number,Special character.");
                return;
            }

            if(userService.isUserExist(mobile,email)){
                response.sendRedirect(request.getContextPath() +"/register.jsp?error=Mobile Number or email already exists.");
                return;
            }

            if(!password.equals(confirmPassword)){
                response.sendRedirect(request.getContextPath() +"/register.jsp?error=password and confirm password do not match.");
                return;
            }

            String encrypt= Encryption.encrypt(password);

            String verificationCode = String.format("%04d", (int)(Math.random() * 10000));

            User user = new User();
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setContact(mobile);
            user.setEmail(email);
            user.setPassword(encrypt);
            user.setVerificationCode(verificationCode);

            userService.addUser(user);

            VerificationMail mail=new VerificationMail(email,verificationCode);
            MailServiceProvider.getInstance().sendMail(mail);

            getServletContext().setAttribute("users",userService.findAllUsers());

            String encode= Base64.getEncoder().encodeToString(email.getBytes());
            response.sendRedirect(request.getContextPath()+"/verify.jsp?id="+encode);
        } catch (Exception e) {
          e.printStackTrace();
        }

    }
}
