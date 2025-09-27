package lk.cleox.bank.app.core.service;

import jakarta.ejb.Remote;
import lk.cleox.bank.app.core.model.MonthlyInterest;
import java.util.Optional;

@Remote
public interface MonthlyInterestService {
    // Optional<MonthlyInterest> getMonthlyInterest();
    MonthlyInterest getMonthlyInterest();
    void setMonthlyInterest(MonthlyInterest monthlyInterest);
     void updateMonthlyInterest(MonthlyInterest monthlyInterest);
}
