package eu.openvalue.examples.jira.controller;

import eu.openvalue.examples.jira.dto.CoffeeBeanBrandResponse;
import eu.openvalue.examples.jira.dto.CreateCoffeeBeanBrandRequest;
import eu.openvalue.examples.jira.service.CoffeeBeanBrandService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/coffee-beans/brands")
public class CoffeeBeanBrandController {

    private final CoffeeBeanBrandService service;

    public CoffeeBeanBrandController(CoffeeBeanBrandService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CoffeeBeanBrandResponse> createBrand(
            @Valid @RequestBody CreateCoffeeBeanBrandRequest request) {
        CoffeeBeanBrandResponse response = service.createBrand(request);
        return ResponseEntity.ok(response);
    }
}
