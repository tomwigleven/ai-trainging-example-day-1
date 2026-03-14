package eu.openvalue.examples.complexity.code.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private double carryForwardCredit;

    protected CustomerEntity() {}

    public CustomerEntity(String email, boolean active, double carryForwardCredit) {
        this.email              = email;
        this.active             = active;
        this.carryForwardCredit = carryForwardCredit;
    }

    public Long    getId()                 { return id; }
    public String  getEmail()              { return email; }
    public boolean isActive()              { return active; }
    public double  getCarryForwardCredit() { return carryForwardCredit; }

    public void setCarryForwardCredit(double carryForwardCredit) {
        this.carryForwardCredit = carryForwardCredit;
    }
}
