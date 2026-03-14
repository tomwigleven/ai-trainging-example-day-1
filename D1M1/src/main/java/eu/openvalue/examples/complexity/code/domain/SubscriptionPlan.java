package eu.openvalue.examples.complexity.code.domain;

public class SubscriptionPlan {

    public enum Tier { BASIC, PROFESSIONAL, ENTERPRISE }

    private final Tier    tier;
    private final double  monthlyPrice;
    private final int     includedUsers;
    private final double  pricePerExtraUser;
    private final boolean volumeDiscountEligible;

    public SubscriptionPlan(Tier tier, double monthlyPrice, int includedUsers,
                             double pricePerExtraUser, boolean volumeDiscountEligible) {
        this.tier                   = tier;
        this.monthlyPrice           = monthlyPrice;
        this.includedUsers          = includedUsers;
        this.pricePerExtraUser      = pricePerExtraUser;
        this.volumeDiscountEligible = volumeDiscountEligible;
    }

    public boolean isUpgradeFrom(SubscriptionPlan other) {
        return this.tier.ordinal() > other.tier.ordinal();
    }

    public Tier    getTier()                    { return tier; }
    public double  getMonthlyPrice()            { return monthlyPrice; }
    public int     getIncludedUsers()           { return includedUsers; }
    public double  getPricePerExtraUser()       { return pricePerExtraUser; }
    public boolean isVolumeDiscountEligible()   { return volumeDiscountEligible; }
}
