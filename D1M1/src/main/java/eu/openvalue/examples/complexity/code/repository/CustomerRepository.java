package eu.openvalue.examples.complexity.code.repository;

import eu.openvalue.examples.complexity.code.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
}
