package eu.openvalue.examples.complexity.code.repository;

import eu.openvalue.examples.complexity.code.domain.SubscriptionStatus;
import eu.openvalue.examples.complexity.code.entity.SubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    Optional<SubscriptionEntity> findByCustomerIdAndStatus(Long customerId, SubscriptionStatus status);
}
