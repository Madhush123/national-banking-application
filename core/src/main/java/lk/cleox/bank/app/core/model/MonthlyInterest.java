package lk.cleox.bank.app.core.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "monthly_interest")
@NamedQueries({

        @NamedQuery(name = "MonthlyInterest.findCurrentInterest", query = "SELECT i FROM MonthlyInterest i ORDER BY i.date DESC")

})
@Cacheable(false)
public class MonthlyInterest implements Serializable {

    @Id
    @Column(name = "interest_id",length = 45,nullable = false,unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long interestId;

    @Column(name = "interest",nullable = false,length = 45)
    private double interest;

    @Column(nullable = false,length = 45)
    private Date date;

    public Long getInterestId() {
        return interestId;
    }

    public void setInterestId(Long interestId) {
        this.interestId = interestId;
    }

    public double getInterest() {
        return interest;
    }

    public void setInterest(double interest) {
        this.interest = interest;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
