package lk.cleox.bank.app.web.security;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import lk.cleox.bank.app.core.model.User;
import lk.cleox.bank.app.core.service.UserService;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class AppIdentityStore implements IdentityStore {

    @EJB
    private UserService userService;

    @Override
    public CredentialValidationResult validate(Credential credential) {
        if (credential instanceof UsernamePasswordCredential) {
            UsernamePasswordCredential upc = (UsernamePasswordCredential) credential;

            if (userService.validate(upc.getCaller(), upc.getPasswordAsString())) {
                Optional<User> user = userService.getUserByEmail(upc.getCaller());

                return new CredentialValidationResult(user.get().getEmail(), Set.of(user.get().getUserType().name()));
            }

        }

        return CredentialValidationResult.INVALID_RESULT;
    }
}
