package eu.openvalue.examples.complexity.code.domain;

import java.time.LocalDate;

public class PlanChangeRequest {

    private final long                   customerId;
    private final SubscriptionPlan.Tier  newTier;
    private final double                 monthlyPrice;
    private final int                    includedUsers;
    private final double                 pricePerExtraUser;
    private final boolean                volumeDiscountEligible;
    private final int                    userCount;
    private final LocalDate              changeDate;

    public PlanChangeRequest(long customerId, SubscriptionPlan.Tier newTier,
                              double monthlyPrice, int includedUsers, double pricePerExtraUser,
                              boolean volumeDiscountEligible, int userCount, LocalDate changeDate) {
        this.customerId             = customerId;
        this.newTier                = newTier;
        this.monthlyPrice           = monthlyPrice;
        this.includedUsers          = includedUsers;
        this.pricePerExtraUser      = pricePerExtraUser;
        this.volumeDiscountEligible = volumeDiscountEligible;
        this.userCount              = userCount;
        this.changeDate             = changeDate;
    }

    public long                  getCustomerId()            { return customerId; }
    public SubscriptionPlan.Tier getNewTier()               { return newTier; }
    public double                getMonthlyPrice()          { return monthlyPrice; }
    public int                   getIncludedUsers()         { return includedUsers; }
    public double                getPricePerExtraUser()     { return pricePerExtraUser; }
    public boolean               isVolumeDiscountEligible() { return volumeDiscountEligible; }
    public int                   getUserCount()             { return userCount; }
    public LocalDate             getChangeDate()            { return changeDate; }
}
