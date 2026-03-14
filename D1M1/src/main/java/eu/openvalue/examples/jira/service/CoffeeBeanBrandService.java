package eu.openvalue.examples.jira.service;

import eu.openvalue.examples.jira.dto.CoffeeBeanBrandResponse;
import eu.openvalue.examples.jira.dto.CreateCoffeeBeanBrandRequest;
import eu.openvalue.examples.jira.entity.CoffeeBeanBrand;
import eu.openvalue.examples.jira.mapper.CoffeeBeanBrandMapper;
import eu.openvalue.examples.jira.repository.CoffeeBeanBrandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CoffeeBeanBrandService {

    private final CoffeeBeanBrandRepository repository;
    private final CoffeeBeanBrandMapper mapper;

    public CoffeeBeanBrandService(CoffeeBeanBrandRepository repository, CoffeeBeanBrandMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public CoffeeBeanBrandResponse createBrand(CreateCoffeeBeanBrandRequest request) {
        if (repository.existsByName(request.name())) {
            throw new IllegalArgumentException("A brand with name '" + request.name() + "' already exists");
        }

        CoffeeBeanBrand brand = mapper.toEntity(request);
        CoffeeBeanBrand savedBrand = repository.save(brand);

        return mapper.toResponse(savedBrand);
    }
}
