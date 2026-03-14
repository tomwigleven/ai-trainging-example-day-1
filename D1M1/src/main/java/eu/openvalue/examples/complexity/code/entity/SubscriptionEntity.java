package eu.openvalue.examples.complexity.code.entity;

import eu.openvalue.examples.complexity.code.domain.SubscriptionPlan;
import eu.openvalue.examples.complexity.code.domain.SubscriptionStatus;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
public class SubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionPlan.Tier planTier;

    @Column(nullable = false)
    private double monthlyPrice;

    @Column(nullable = false)
    private int includedUsers;

    @Column(nullable = false)
    private double pricePerExtraUser;

    @Column(nullable = false)
    private boolean volumeDiscountEligible;

    @Column(nullable = false)
    private int userCount;

    @Column(nullable = false)
    private LocalDate billingCycleStart;

    @Column(nullable = false)
    private LocalDate billingCycleEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status;

    protected SubscriptionEntity() {}

    public SubscriptionEntity(Long customerId, SubscriptionPlan.Tier planTier,
                               double monthlyPrice, int includedUsers, double pricePerExtraUser,
                               boolean volumeDiscountEligible, int userCount,
                               LocalDate billingCycleStart, LocalDate billingCycleEnd,
                               SubscriptionStatus status) {
        this.customerId             = customerId;
        this.planTier               = planTier;
        this.monthlyPrice           = monthlyPrice;
        this.includedUsers          = includedUsers;
        this.pricePerExtraUser      = pricePerExtraUser;
        this.volumeDiscountEligible = volumeDiscountEligible;
        this.userCount              = userCount;
        this.billingCycleStart      = billingCycleStart;
        this.billingCycleEnd        = billingCycleEnd;
        this.status                 = status;
    }

    public Long                  getId()                    { return id; }
    public Long                  getCustomerId()            { return customerId; }
    public SubscriptionPlan.Tier getPlanTier()              { return planTier; }
    public double                getMonthlyPrice()          { return monthlyPrice; }
    public int                   getIncludedUsers()         { return includedUsers; }
    public double                getPricePerExtraUser()     { return pricePerExtraUser; }
    public boolean               isVolumeDiscountEligible() { return volumeDiscountEligible; }
    public int                   getUserCount()             { return userCount; }
    public LocalDate             getBillingCycleStart()     { return billingCycleStart; }
    public LocalDate             getBillingCycleEnd()       { return billingCycleEnd; }
    public SubscriptionStatus    getStatus()                { return status; }

    public void setPlanTier(SubscriptionPlan.Tier planTier)              { this.planTier = planTier; }
    public void setMonthlyPrice(double monthlyPrice)                      { this.monthlyPrice = monthlyPrice; }
    public void setIncludedUsers(int includedUsers)                       { this.includedUsers = includedUsers; }
    public void setPricePerExtraUser(double pricePerExtraUser)            { this.pricePerExtraUser = pricePerExtraUser; }
    public void setVolumeDiscountEligible(boolean volumeDiscountEligible) { this.volumeDiscountEligible = volumeDiscountEligible; }
    public void setUserCount(int userCount)                               { this.userCount = userCount; }
}
