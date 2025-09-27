package lk.cleox.bank.app.banking;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lk.cleox.bank.app.core.model.MonthlyInterest;
import lk.cleox.bank.app.core.service.MonthlyInterestService;

import java.util.Date;
import java.util.Optional;

@Stateless
public class MonthlyInterestServiceBean implements MonthlyInterestService {

    @PersistenceContext
    private EntityManager em;

    @Override
    public MonthlyInterest getMonthlyInterest() {
        try {
            return em.createNamedQuery("MonthlyInterest.findCurrentInterest", MonthlyInterest.class)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public void setMonthlyInterest(MonthlyInterest monthlyInterest) {
        em.persist(monthlyInterest);
    }

    @Override
    @RolesAllowed("ADMIN")
    public void updateMonthlyInterest(MonthlyInterest monthlyInterest) {
            em.merge(monthlyInterest);
    }
}
