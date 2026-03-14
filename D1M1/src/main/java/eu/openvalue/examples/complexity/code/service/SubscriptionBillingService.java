package eu.openvalue.examples.complexity.code.service;

import eu.openvalue.examples.complexity.code.domain.*;
import eu.openvalue.examples.complexity.code.entity.CustomerEntity;
import eu.openvalue.examples.complexity.code.entity.InvoiceEntity;
import eu.openvalue.examples.complexity.code.entity.SubscriptionEntity;
import eu.openvalue.examples.complexity.code.repository.CustomerRepository;
import eu.openvalue.examples.complexity.code.repository.InvoiceRepository;
import eu.openvalue.examples.complexity.code.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SubscriptionBillingService {

    private static final double TAX_RATE                  = 0.21;
    private static final double VOLUME_DISCOUNT_RATE      = 0.10;
    private static final int    VOLUME_DISCOUNT_THRESHOLD = 50;

    private final CustomerRepository     customerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository      invoiceRepository;

    public SubscriptionBillingService(CustomerRepository customerRepository,
                                       SubscriptionRepository subscriptionRepository,
                                       InvoiceRepository invoiceRepository) {
        this.customerRepository     = customerRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository      = invoiceRepository;
    }

    // -------------------------------------------------------------------------
    // Public entry point
    // -------------------------------------------------------------------------

    public BillingAdjustment processPlanChange(PlanChangeRequest request) {
        CustomerEntity     customer     = loadAndValidateCustomer(request.getCustomerId());
        SubscriptionEntity subscription = loadAndValidateSubscription(request.getCustomerId());

        validateNoUnpaidInvoices(request.getCustomerId());
        validateChangeDateWithinCycle(request.getChangeDate(), subscription);

        BillingCycle     cycle       = toBillingCycle(subscription);
        SubscriptionPlan currentPlan = toSubscriptionPlan(subscription);
        SubscriptionPlan newPlan     = toSubscriptionPlan(request);

        BillingAdjustment rawAdjustment   = calculatePlanChangeBilling(
                currentPlan, newPlan, request.getUserCount(), cycle, request.getChangeDate());

        BillingAdjustment finalAdjustment = applyCarryForwardCredit(
                rawAdjustment, customer.getCarryForwardCredit());

        persistPlanChange(customer, subscription, finalAdjustment, request);

        return finalAdjustment;
    }

    // -------------------------------------------------------------------------
    // Loading and validation
    // -------------------------------------------------------------------------

    private CustomerEntity loadAndValidateCustomer(long customerId) {
        return customerRepository.findById(customerId)
                .filter(CustomerEntity::isActive)
                .orElseThrow(() -> new PlanChangeException(
                        "Customer not found or inactive: " + customerId));
    }

    private SubscriptionEntity loadAndValidateSubscription(long customerId) {
        return subscriptionRepository
                .findByCustomerIdAndStatus(customerId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new PlanChangeException(
                        "No active subscription found for customer: " + customerId));
    }

    private void validateNoUnpaidInvoices(long customerId) {
        List<InvoiceEntity> unpaidInvoices =
                invoiceRepository.findByCustomerIdAndStatus(customerId, InvoiceStatus.PENDING);

        if (!unpaidInvoices.isEmpty()) {
            throw new PlanChangeException(
                    "Customer has " + unpaidInvoices.size() + " unpaid invoice(s). " +
                    "Plan change is not allowed until all invoices are settled.");
        }
    }

    private void validateChangeDateWithinCycle(LocalDate changeDate, SubscriptionEntity subscription) {
        boolean beforeCycleStart = changeDate.isBefore(subscription.getBillingCycleStart());
        boolean afterCycleEnd    = !changeDate.isBefore(subscription.getBillingCycleEnd());

        if (beforeCycleStart || afterCycleEnd) {
            throw new PlanChangeException(
                    "Change date " + changeDate + " is outside the current billing cycle (" +
                    subscription.getBillingCycleStart() + " – " + subscription.getBillingCycleEnd() + ").");
        }
    }

    private BillingCycle toBillingCycle(SubscriptionEntity subscription) {
        return new BillingCycle(subscription.getBillingCycleStart(), subscription.getBillingCycleEnd());
    }

    private SubscriptionPlan toSubscriptionPlan(SubscriptionEntity subscription) {
        return new SubscriptionPlan(
                subscription.getPlanTier(),
                subscription.getMonthlyPrice(),
                subscription.getIncludedUsers(),
                subscription.getPricePerExtraUser(),
                subscription.isVolumeDiscountEligible());
    }

    private SubscriptionPlan toSubscriptionPlan(PlanChangeRequest request) {
        return new SubscriptionPlan(
                request.getNewTier(),
                request.getMonthlyPrice(),
                request.getIncludedUsers(),
                request.getPricePerExtraUser(),
                request.isVolumeDiscountEligible());
    }

     private BillingAdjustment applyCarryForwardCredit(BillingAdjustment adjustment,
                                                       double existingCarryForward) {
        if (existingCarryForward <= 0 || adjustment.getTotalDue() <= 0) {
            double mergedCarryForward = round(existingCarryForward + adjustment.getCarryForwardCredit());
            return new BillingAdjustment(
                    adjustment.getCreditAmount(),
                    adjustment.getChargeAmount(),
                    adjustment.getTaxAmount(),
                    adjustment.getTotalDue(),
                    mergedCarryForward);
        }

        double appliedCredit      = Math.min(existingCarryForward, adjustment.getTotalDue());
        double reducedTotal       = round(adjustment.getTotalDue() - appliedCredit);
        double remainingExisting  = round(existingCarryForward - appliedCredit);
        double mergedCarryForward = round(remainingExisting + adjustment.getCarryForwardCredit());

        return new BillingAdjustment(
                adjustment.getCreditAmount(),
                adjustment.getChargeAmount(),
                adjustment.getTaxAmount(),
                reducedTotal,
                mergedCarryForward);
    }

    private void persistPlanChange(CustomerEntity customer, SubscriptionEntity subscription,
                                    BillingAdjustment adjustment, PlanChangeRequest request) {
        updateCustomerCarryForward(customer, adjustment.getCarryForwardCredit());
        createInvoice(customer.getId(), subscription.getId(), adjustment);
        updateSubscription(subscription, request);
    }

    private void updateCustomerCarryForward(CustomerEntity customer, double newCarryForward) {
        customer.setCarryForwardCredit(newCarryForward);
        customerRepository.save(customer);
    }

    private void createInvoice(Long customerId, Long subscriptionId, BillingAdjustment adjustment) {
        InvoiceEntity invoice = new InvoiceEntity(
                customerId,
                subscriptionId,
                adjustment.getCreditAmount(),
                adjustment.getChargeAmount(),
                adjustment.getTaxAmount(),
                adjustment.getTotalDue(),
                adjustment.getCarryForwardCredit());
        invoiceRepository.save(invoice);
    }

    private void updateSubscription(SubscriptionEntity subscription, PlanChangeRequest request) {
        subscription.setPlanTier(request.getNewTier());
        subscription.setMonthlyPrice(request.getMonthlyPrice());
        subscription.setIncludedUsers(request.getIncludedUsers());
        subscription.setPricePerExtraUser(request.getPricePerExtraUser());
        subscription.setVolumeDiscountEligible(request.isVolumeDiscountEligible());
        subscription.setUserCount(request.getUserCount());
        subscriptionRepository.save(subscription);
    }

    BillingAdjustment calculatePlanChangeBilling(
            SubscriptionPlan currentPlan,
            SubscriptionPlan newPlan,
            int userCount,
            BillingCycle cycle,
            LocalDate changeDate) {

        double creditAmount     = calculateProrationCredit(currentPlan, userCount, cycle, changeDate);
        double baseCharge       = calculateProrationCharge(newPlan, userCount, cycle, changeDate);
        double discountedCharge = applyVolumeDiscount(baseCharge, newPlan, currentPlan, userCount);
        double netBeforeTax     = discountedCharge - creditAmount;
        double taxAmount        = calculateTax(netBeforeTax);
        double netAfterTax      = netBeforeTax + taxAmount;

        return resolveAdjustment(creditAmount, discountedCharge, taxAmount, netAfterTax);
    }

    private double calculateProrationCredit(SubscriptionPlan plan, int userCount,
                                            BillingCycle cycle, LocalDate changeDate) {
        double dailyRate     = calculateDailyRate(plan, userCount, cycle);
        int    remainingDays = cycle.remainingDays(changeDate);
        return round(dailyRate * remainingDays);
    }

    private double calculateProrationCharge(SubscriptionPlan plan, int userCount,
                                            BillingCycle cycle, LocalDate changeDate) {
        double dailyRate     = calculateDailyRate(plan, userCount, cycle);
        int    remainingDays = cycle.remainingDays(changeDate);
        return round(dailyRate * remainingDays);
    }

    private double calculateDailyRate(SubscriptionPlan plan, int userCount, BillingCycle cycle) {
        double totalMonthlyRate = plan.getMonthlyPrice() + calculateUserSurcharge(plan, userCount);
        return totalMonthlyRate / cycle.totalDays();
    }

    private double calculateUserSurcharge(SubscriptionPlan plan, int userCount) {
        int extraUsers = Math.max(0, userCount - plan.getIncludedUsers());
        return extraUsers * plan.getPricePerExtraUser();
    }

    private double applyVolumeDiscount(double chargeAmount, SubscriptionPlan newPlan,
                                       SubscriptionPlan currentPlan, int userCount) {
        if (isVolumeDiscountApplicable(newPlan, currentPlan, userCount)) {
            return round(chargeAmount * (1 - VOLUME_DISCOUNT_RATE));
        }
        return chargeAmount;
    }

    private boolean isVolumeDiscountApplicable(SubscriptionPlan newPlan,
                                               SubscriptionPlan currentPlan, int userCount) {
        return newPlan.isUpgradeFrom(currentPlan)
            && newPlan.isVolumeDiscountEligible()
            && userCount >= VOLUME_DISCOUNT_THRESHOLD;
    }

    private double calculateTax(double netBeforeTax) {
        if (netBeforeTax <= 0) return 0;
        return round(netBeforeTax * TAX_RATE);
    }

    private BillingAdjustment resolveAdjustment(double credit, double charge,
                                                double tax, double netAfterTax) {
        if (netAfterTax < 0) {
            return new BillingAdjustment(credit, charge, 0.0, 0.0, round(Math.abs(netAfterTax)));
        }
        return new BillingAdjustment(credit, charge, tax, round(netAfterTax), 0.0);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
