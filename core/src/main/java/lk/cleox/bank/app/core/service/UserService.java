package lk.cleox.bank.app.core.service;

import jakarta.ejb.Remote;
import lk.cleox.bank.app.core.model.User;
import java.util.List;
import java.util.Optional;

@Remote
public interface UserService {
    Optional<User> getUserById(Long id);
    Optional<User> getUserByEmail(String email);
    void addUser(User user);
    void updateUser(User user);
    boolean validate(String email, String password);
    boolean isUserExist(String contact, String email);
    List<User> findAllUsers();
    List<User> findAllAdmins();
}
