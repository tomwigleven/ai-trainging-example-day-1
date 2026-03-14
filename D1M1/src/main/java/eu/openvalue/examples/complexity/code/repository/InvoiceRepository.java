package eu.openvalue.examples.complexity.code.repository;

import eu.openvalue.examples.complexity.code.domain.InvoiceStatus;
import eu.openvalue.examples.complexity.code.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {

    List<InvoiceEntity> findByCustomerIdAndStatus(Long customerId, InvoiceStatus status);
}
