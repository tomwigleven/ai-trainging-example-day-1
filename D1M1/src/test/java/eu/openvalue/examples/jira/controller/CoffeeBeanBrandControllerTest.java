package eu.openvalue.examples.jira.controller;

import eu.openvalue.examples.jira.dto.CoffeeBeanBrandResponse;
import eu.openvalue.examples.jira.dto.CreateCoffeeBeanBrandRequest;
import eu.openvalue.examples.jira.exception.GlobalExceptionHandler;
import eu.openvalue.examples.jira.service.CoffeeBeanBrandService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CoffeeBeanBrandControllerTest {

    private MockMvc mockMvc;
    private StubCoffeeBeanBrandService stubService;

    @BeforeEach
    void setUp() {
        stubService = new StubCoffeeBeanBrandService();
        CoffeeBeanBrandController controller = new CoffeeBeanBrandController(stubService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createBrand_withValidRequest_shouldReturnCreatedBrand() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 3, 14, 12, 0, 0);
        stubService.responseToReturn = new CoffeeBeanBrandResponse(
                1L, "Ethiopian Yirgacheffe", "Ethiopia", "MEDIUM",
                List.of("fruity", "floral", "citrus"), true, now
        );

        mockMvc.perform(post("/api/v1/coffee-beans/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ethiopian Yirgacheffe",
                                  "origin": "Ethiopia",
                                  "roastLevel": "MEDIUM",
                                  "flavorNotes": ["fruity", "floral", "citrus"],
                                  "organic": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ethiopian Yirgacheffe"))
                .andExpect(jsonPath("$.origin").value("Ethiopia"))
                .andExpect(jsonPath("$.roastLevel").value("MEDIUM"))
                .andExpect(jsonPath("$.organic").value(true))
                .andExpect(jsonPath("$.flavorNotes[0]").value("fruity"));
    }

    @Test
    void createBrand_withMissingName_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/coffee-beans/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "origin": "Ethiopia",
                                  "roastLevel": "MEDIUM",
                                  "organic": true
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBrand_withBlankName_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/coffee-beans/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "origin": "Ethiopia",
                                  "roastLevel": "MEDIUM",
                                  "organic": false
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBrand_withDuplicateName_shouldReturnBadRequest() throws Exception {
        stubService.exceptionToThrow = new IllegalArgumentException("A brand with name 'Test' already exists");

        mockMvc.perform(post("/api/v1/coffee-beans/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test",
                                  "origin": "Brazil",
                                  "roastLevel": "DARK",
                                  "organic": false
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A brand with name 'Test' already exists"));
    }

    @Test
    void createBrand_withMissingOrigin_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/coffee-beans/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Some Brand",
                                  "roastLevel": "LIGHT",
                                  "organic": false
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    /**
     * Simple stub to avoid Mockito/Byte Buddy compatibility issues with Java 24.
     */
    static class StubCoffeeBeanBrandService extends CoffeeBeanBrandService {
        CoffeeBeanBrandResponse responseToReturn;
        RuntimeException exceptionToThrow;

        StubCoffeeBeanBrandService() {
            super(null, null);
        }

        @Override
        public CoffeeBeanBrandResponse createBrand(CreateCoffeeBeanBrandRequest request) {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return responseToReturn;
        }
    }
}
