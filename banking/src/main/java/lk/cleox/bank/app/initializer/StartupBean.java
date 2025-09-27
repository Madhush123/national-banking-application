package lk.cleox.bank.app.initializer;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lk.cleox.bank.app.core.model.MonthlyInterest;
import lk.cleox.bank.app.core.model.Status;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.model.UserType;
import lk.cleox.bank.app.core.service.MonthlyInterestService;
import lk.cleox.bank.app.core.service.UserService;
import lk.cleox.bank.app.core.util.Encryption;

import java.util.Date;
import java.util.List;

@Singleton
@Startup
public class StartupBean {

    /*@PersistenceContext
    private EntityManager em;*/

    @EJB
    MonthlyInterestService monthlyInterestService;

    @EJB
    UserService userService;

    @PostConstruct
    @Transactional
    public void init() {

       MonthlyInterest interest= monthlyInterestService.getMonthlyInterest();

        if (interest==null) {
            MonthlyInterest mi = new MonthlyInterest();
            mi.setInterest(0.0);
            mi.setDate(new Date());
            monthlyInterestService.setMonthlyInterest(mi);
        }

      List<User> adminList=  userService.findAllAdmins();

        if (adminList.isEmpty()) {
            User user = new User();

            String encrypt= Encryption.encrypt("1234");

            user.setFirstName("Kasun");
            user.setLastName("Perera");
            user.setContact("076044033");
            user.setEmail("kasun@gmail.com");
            user.setPassword(encrypt);
            user.setUserType(UserType.ADMIN);
            user.setStatus(Status.ACTIVE);
            user.setVerificationCode("1111");
            userService.addUser(user);
        }

    }
}
