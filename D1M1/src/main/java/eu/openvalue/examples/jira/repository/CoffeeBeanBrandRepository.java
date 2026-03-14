package eu.openvalue.examples.jira.repository;

import eu.openvalue.examples.jira.entity.CoffeeBeanBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoffeeBeanBrandRepository extends JpaRepository<CoffeeBeanBrand, Long> {

    boolean existsByName(String name);
}
