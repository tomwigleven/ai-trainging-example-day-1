package eu.openvalue.examples.jira.service;

import eu.openvalue.examples.jira.dto.CoffeeBeanBrandResponse;
import eu.openvalue.examples.jira.dto.CreateCoffeeBeanBrandRequest;
import eu.openvalue.examples.jira.entity.CoffeeBeanBrand;
import eu.openvalue.examples.jira.entity.RoastLevel;
import eu.openvalue.examples.jira.mapper.CoffeeBeanBrandMapper;
import eu.openvalue.examples.jira.repository.CoffeeBeanBrandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoffeeBeanBrandServiceTest {

    @Mock
    private CoffeeBeanBrandRepository repository;

    private CoffeeBeanBrandMapper mapper;

    private CoffeeBeanBrandService service;

    private CreateCoffeeBeanBrandRequest validRequest;

    @BeforeEach
    void setUp() {
        mapper = new CoffeeBeanBrandMapper();
        service = new CoffeeBeanBrandService(repository, mapper);

        validRequest = new CreateCoffeeBeanBrandRequest(
                "Ethiopian Yirgacheffe",
                "Ethiopia",
                "MEDIUM",
                List.of("fruity", "floral", "citrus"),
                true
        );
    }

    @Test
    void createBrand_withValidRequest_shouldReturnCreatedBrand() throws Exception {
        CoffeeBeanBrand savedBrand = new CoffeeBeanBrand();
        setField(savedBrand, "id", 1L);
        savedBrand.setName("Ethiopian Yirgacheffe");
        savedBrand.setOrigin("Ethiopia");
        savedBrand.setRoastLevel(RoastLevel.MEDIUM);
        savedBrand.setFlavorNotes(List.of("fruity", "floral", "citrus"));
        savedBrand.setOrganic(true);
        setField(savedBrand, "createdAt", LocalDateTime.now());

        when(repository.existsByName(validRequest.name())).thenReturn(false);
        when(repository.save(any(CoffeeBeanBrand.class))).thenReturn(savedBrand);

        CoffeeBeanBrandResponse result = service.createBrand(validRequest);

        assertNotNull(result);
        assertEquals("Ethiopian Yirgacheffe", result.name());
        assertEquals("Ethiopia", result.origin());
        assertEquals("MEDIUM", result.roastLevel());
        assertTrue(result.organic());

        verify(repository).existsByName(validRequest.name());
        verify(repository).save(any(CoffeeBeanBrand.class));
    }

    @Test
    void createBrand_withDuplicateName_shouldThrowException() {
        when(repository.existsByName(validRequest.name())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.createBrand(validRequest)
        );

        assertTrue(exception.getMessage().contains("already exists"));
        verify(repository, never()).save(any());
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
