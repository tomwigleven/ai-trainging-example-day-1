package eu.openvalue.examples.jira.mapper;

import eu.openvalue.examples.jira.dto.CreateCoffeeBeanBrandRequest;
import eu.openvalue.examples.jira.dto.CoffeeBeanBrandResponse;
import eu.openvalue.examples.jira.entity.CoffeeBeanBrand;
import eu.openvalue.examples.jira.entity.RoastLevel;
import org.springframework.stereotype.Component;

@Component
public class CoffeeBeanBrandMapper {

    public CoffeeBeanBrand toEntity(CreateCoffeeBeanBrandRequest request) {
        CoffeeBeanBrand brand = new CoffeeBeanBrand();
        brand.setName(request.name());
        brand.setOrigin(request.origin());
        brand.setRoastLevel(RoastLevel.valueOf(request.roastLevel()));
        brand.setFlavorNotes(request.flavorNotes());
        brand.setOrganic(request.organic());
        return brand;
    }

    public CoffeeBeanBrandResponse toResponse(CoffeeBeanBrand brand) {
        return new CoffeeBeanBrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getOrigin(),
                brand.getRoastLevel().name(),
                brand.getFlavorNotes(),
                brand.isOrganic(),
                brand.getCreatedAt()
        );
    }
}
