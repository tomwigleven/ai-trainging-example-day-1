package eu.openvalue.examples.complexity.code.entity;

import eu.openvalue.examples.complexity.code.domain.InvoiceStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
public class InvoiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long subscriptionId;

    @Column(nullable = false)
    private double creditAmount;

    @Column(nullable = false)
    private double chargeAmount;

    @Column(nullable = false)
    private double taxAmount;

    @Column(nullable = false)
    private double totalDue;

    @Column(nullable = false)
    private double carryForwardCredit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected InvoiceEntity() {}

    public InvoiceEntity(Long customerId, Long subscriptionId, double creditAmount,
                          double chargeAmount, double taxAmount, double totalDue,
                          double carryForwardCredit) {
        this.customerId         = customerId;
        this.subscriptionId     = subscriptionId;
        this.creditAmount       = creditAmount;
        this.chargeAmount       = chargeAmount;
        this.taxAmount          = taxAmount;
        this.totalDue           = totalDue;
        this.carryForwardCredit = carryForwardCredit;
        this.status             = InvoiceStatus.PENDING;
        this.createdAt          = LocalDateTime.now();
    }

    public Long          getId()                 { return id; }
    public Long          getCustomerId()         { return customerId; }
    public Long          getSubscriptionId()     { return subscriptionId; }
    public double        getCreditAmount()       { return creditAmount; }
    public double        getChargeAmount()       { return chargeAmount; }
    public double        getTaxAmount()          { return taxAmount; }
    public double        getTotalDue()           { return totalDue; }
    public double        getCarryForwardCredit() { return carryForwardCredit; }
    public InvoiceStatus getStatus()             { return status; }
    public LocalDateTime getCreatedAt()          { return createdAt; }
}
