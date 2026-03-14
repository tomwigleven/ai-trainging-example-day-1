package eu.openvalue.examples.complexity.code.domain;

public class BillingAdjustment {

    private final double creditAmount;
    private final double chargeAmount;
    private final double taxAmount;
    private final double totalDue;
    private final double carryForwardCredit;

    public BillingAdjustment(double creditAmount, double chargeAmount, double taxAmount,
                              double totalDue, double carryForwardCredit) {
        this.creditAmount       = creditAmount;
        this.chargeAmount       = chargeAmount;
        this.taxAmount          = taxAmount;
        this.totalDue           = totalDue;
        this.carryForwardCredit = carryForwardCredit;
    }

    public boolean hasCarryForwardCredit()  { return carryForwardCredit > 0; }
    public double  getCreditAmount()        { return creditAmount; }
    public double  getChargeAmount()        { return chargeAmount; }
    public double  getTaxAmount()           { return taxAmount; }
    public double  getTotalDue()            { return totalDue; }
    public double  getCarryForwardCredit()  { return carryForwardCredit; }
}
