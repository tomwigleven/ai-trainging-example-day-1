package eu.openvalue.examples.jira.mapper;

import eu.openvalue.examples.jira.dto.CoffeeBeanBrandResponse;
import eu.openvalue.examples.jira.dto.CreateCoffeeBeanBrandRequest;
import eu.openvalue.examples.jira.entity.CoffeeBeanBrand;
import eu.openvalue.examples.jira.entity.RoastLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoffeeBeanBrandMapperTest {

    private CoffeeBeanBrandMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CoffeeBeanBrandMapper();
    }

    @Test
    void toEntity_shouldMapAllFields() {
        CreateCoffeeBeanBrandRequest request = new CreateCoffeeBeanBrandRequest(
                "Colombian Supremo",
                "Colombia",
                "DARK",
                List.of("chocolate", "nutty"),
                false
        );

        CoffeeBeanBrand entity = mapper.toEntity(request);

        assertEquals("Colombian Supremo", entity.getName());
        assertEquals("Colombia", entity.getOrigin());
        assertEquals(RoastLevel.DARK, entity.getRoastLevel());
        assertEquals(List.of("chocolate", "nutty"), entity.getFlavorNotes());
        assertFalse(entity.isOrganic());
        assertNull(entity.getId());
        assertNull(entity.getCreatedAt());
    }

    @Test
    void toEntity_withNullFlavorNotes_shouldMapNullFlavorNotes() {
        CreateCoffeeBeanBrandRequest request = new CreateCoffeeBeanBrandRequest(
                "Test Brand",
                "Brazil",
                "LIGHT",
                null,
                true
        );

        CoffeeBeanBrand entity = mapper.toEntity(request);

        assertNull(entity.getFlavorNotes());
        assertTrue(entity.isOrganic());
    }

    @Test
    void toEntity_withInvalidRoastLevel_shouldThrowException() {
        CreateCoffeeBeanBrandRequest request = new CreateCoffeeBeanBrandRequest(
                "Test Brand",
                "Brazil",
                "EXTRA_DARK",
                List.of(),
                false
        );

        assertThrows(IllegalArgumentException.class, () -> mapper.toEntity(request));
    }

    @Test
    void toResponse_shouldMapAllFields() throws Exception {
        LocalDateTime now = LocalDateTime.now();

        CoffeeBeanBrand brand = new CoffeeBeanBrand();
        setField(brand, "id", 42L);
        brand.setName("Kenyan AA");
        brand.setOrigin("Kenya");
        brand.setRoastLevel(RoastLevel.MEDIUM_DARK);
        brand.setFlavorNotes(List.of("berry", "wine"));
        brand.setOrganic(true);
        setField(brand, "createdAt", now);

        CoffeeBeanBrandResponse response = mapper.toResponse(brand);

        assertEquals(42L, response.id());
        assertEquals("Kenyan AA", response.name());
        assertEquals("Kenya", response.origin());
        assertEquals("MEDIUM_DARK", response.roastLevel());
        assertEquals(List.of("berry", "wine"), response.flavorNotes());
        assertTrue(response.organic());
        assertEquals(now, response.createdAt());
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
