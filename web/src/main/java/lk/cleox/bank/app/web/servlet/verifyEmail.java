package lk.cleox.bank.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.UserService;
import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

@WebServlet("/verify")
public class verifyEmail extends HttpServlet {

    @EJB
    private UserService userService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        try{
            String code=request.getParameter("code");
            String id=request.getParameter("id");

            byte[] bytes= Base64.getDecoder().decode(id);
            String email=new String(bytes);

            Optional<User> user=userService.getUserByEmail(email);
            if(user.isPresent()){

                if(!user.get().getStatus().equals(Status.ACTIVE)){
                    if(user.get().getVerificationCode().equals(code)){
                        user.get().setStatus(Status.ACTIVE);
                        userService.updateUser(user.get());
                        response.sendRedirect(request.getContextPath()+"/index.jsp?success=Email verification complete. Please log in your account.");
                    }else{
                        response.sendRedirect(request.getContextPath()+"/verify.jsp?error=Invalid verification code.&id="+id);
                    }
                }else {
                    response.sendRedirect(request.getContextPath()+"/verify.jsp?error=Email already verified.&id="+id);
                }

            }else{
                response.sendRedirect(request.getContextPath()+"/verify.jsp?error=User not found.&id="+id);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
