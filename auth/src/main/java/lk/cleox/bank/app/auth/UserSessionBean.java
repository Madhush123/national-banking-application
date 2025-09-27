package lk.cleox.bank.app.auth;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.model.UserType;
import lk.cleox.bank.app.core.service.UserService;
import java.util.List;
import java.util.Optional;

@Stateless
public class UserSessionBean implements UserService {

    @PersistenceContext
    private EntityManager em;


    @Override
    public Optional<User> getUserById(Long id) {
        try{
        return Optional.ofNullable(em.find(User.class, id));

        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<User> getUserByEmail(String email) {

        try{
            TypedQuery<User> query= em.createNamedQuery("User.findByEmail", User.class)
                    .setParameter("email", email);

            return Optional.ofNullable(query.getSingleResult());

        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public void addUser(User user) {
        em.persist(user);
    }

    @Override
    public void updateUser(User user) {
        em.merge(user);
    }


    @Override
    public boolean validate(String email, String password) {

        try {
            User user = em.createNamedQuery("User.findByEmail", User.class)
                    .setParameter("email", email).getSingleResult();
            return user != null && user.getPassword().equals(password);

        } catch (NoResultException e) {
            System.out.println("User not found: " + email);
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean isUserExist(String contact, String email) {
        try {
            User user = em.createNamedQuery("User.findUserIsExist", User.class)
                    .setParameter("contact", contact).setParameter("email", email).getSingleResult();

            return user != null;
        } catch (NoResultException e) {
            return false;
        }

    }

    @Override
    public List<User> findAllUsers() {
        return em.createNamedQuery("User.findAllUser", User.class)
                .setParameter("userType", UserType.USER)
                .getResultList();
    }

    @Override
    public List<User> findAllAdmins() {
        return em.createNamedQuery("User.findAllAdmins", User.class)
                .setParameter("userType", UserType.ADMIN)
                .getResultList();
    }
}
