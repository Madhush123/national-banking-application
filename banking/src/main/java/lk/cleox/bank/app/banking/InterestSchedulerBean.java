package lk.cleox.bank.app.banking;

import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Stateless;
import lk.cleox.bank.app.core.service.AccountService;

@Stateless
public class InterestSchedulerBean {

    @EJB
    private AccountService accountService;

    // @Schedule( hour = "20", minute = "43", second = "00", persistent = true) //testing

    @Schedule(dayOfMonth = "Last", hour = "23", minute = "59",persistent = true)
    public void applyMonthlyInterest() {
        System.out.println("Running monthly interest scheduler...");
        accountService.applyInterestToAllAccounts();
    }
}
