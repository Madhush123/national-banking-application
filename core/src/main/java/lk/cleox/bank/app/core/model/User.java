package lk.cleox.bank.app.core.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@NamedQueries({
        @NamedQuery(name = "User.findByEmail", query = "select u from User u where u.email =:email"),
        @NamedQuery(name = "User.findByEmailAndPassword",
                query = "select u from User u where u.email =:email and u.password=:password"),
        @NamedQuery(name = "User.findUserIsExist",
                query = "select u from User u where u.contact =:contact or u.email=:email"),
        @NamedQuery(name = "User.findAllUser",
                query = "select u from User u where u.userType=:userType"),
        @NamedQuery(name = "User.findAllAdmins",
                query = "select u from User u where u.userType=:userType"),

})
@Cacheable(false)
public class User implements java.io.Serializable {
    @Id
    @Column(name = "user_id",length = 45,nullable = false,unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(name = "first_name",nullable = false,length = 45)
    private String firstName;

    @Column(name = "last_name",nullable = false,length = 45)
    private String lastName;

    @Column(unique = true,nullable = false,length = 10)
    private String contact;

    @Column(unique = true,nullable = false,length = 45)
    private String email;

    @Column(unique = true,length = 45)
    private String nic;

    @Column(name = "address_line_1",length = 45)
    private String addressLine1;

    @Column(name = "address_line_2",length = 45)
    private String addressLine2;

    @Column(name = "city",length = 45)
    private String city;

    @Column(name = "postal_code",length = 45)
    private String postalCode;

    @Column(nullable = false,length = 45)
    private String password;

    @Column(nullable = false,length = 4)
    private String verificationCode;

    @Column(name = "user_type", nullable = false,length = 45)
    @Enumerated(EnumType.STRING)
    private UserType userType = UserType.USER;

    @Column(nullable = false,length = 45)
    @Enumerated(EnumType.STRING)
    private Status status=Status.INACTIVE;

    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<Account> accounts = new ArrayList<Account>();

    public User() {
    }

    public User(String firstName,String lastName, String email, String contact, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.contact = contact;
        this.password = password;
    }


    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return firstName;
    }

    public void setName(String firstName) {
        this.firstName = firstName;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }


}
