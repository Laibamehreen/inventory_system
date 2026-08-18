package org.inventory.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.inventory.InventoryApplication;
import org.inventory.dto.request.CreateProductRequest;
import org.inventory.dto.request.LoginRequest;
import org.inventory.dto.response.AuthResponse;
import org.inventory.entity.Role;
import org.inventory.entity.User;
import org.inventory.repository.ProductRepository;
import org.inventory.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = InventoryApplication.class)
@ActiveProfiles("test")
@Transactional
public class ProductFlowE2ETest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private String ownerToken;
    private String salesToken;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        productRepository.deleteAll();
        userRepository.deleteAll();

        // 1. Seed Owner User
        User owner = User.builder()
                .username("owner_admin")
                .password(passwordEncoder.encode("Admin@1234"))
                .role(Role.OWNER)
                .enabled(true)
                .build();
        userRepository.save(owner);

        // 2. Seed Sales User
        User sales = User.builder()
                .username("sales_user")
                .password(passwordEncoder.encode("Sales@1234"))
                .role(Role.SALES_USER)
                .enabled(true)
                .build();
        userRepository.save(sales);

        // 3. Obtain Owner JWT
        LoginRequest ownerLogin = new LoginRequest("owner_admin", "Admin@1234");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ownerLogin)))
                .andReturn();

        System.out.println(result.getResponse().getStatus());
        System.out.println(result.getResponse().getContentAsString());

        AuthResponse ownerAuth = objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);
        ownerToken = "Bearer " + ownerAuth.getToken();

        // 4. Obtain Sales User JWT
        LoginRequest salesLogin = new LoginRequest("sales_user", "Sales@1234");
        MvcResult salesResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(salesLogin)))
                .andExpect(status().isOk())
                .andReturn();
        AuthResponse salesAuth = objectMapper.readValue(salesResult.getResponse().getContentAsString(), AuthResponse.class);
        salesToken = "Bearer " + salesAuth.getToken();
    }

    @Test
    @DisplayName("E2E: Owner creates product -> Product is persisted -> Sales user retrieves product list")
    void fullProductCreationAndRetrievalFlow() throws Exception {
        CreateProductRequest createRequest = new CreateProductRequest();
        createRequest.setName("Ergonomic Chair");
        createRequest.setSku("CHR-900");
        createRequest.setPrice(BigDecimal.valueOf(199.99));
        createRequest.setCount(15);

        MockMultipartFile productPart = new MockMultipartFile(
                "product", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(createRequest)
        );

        // Step 1: Owner creates product
        mockMvc.perform(multipart("/api/v1/products")
                        .file(productPart)
                        .header("Authorization", ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.responseCode").value("201"))
                .andExpect(jsonPath("$.data[0].sku").value("CHR-900"));

        // Step 2: Sales User retrieves product
        mockMvc.perform(get("/api/v1/products")
                        .header("Authorization", salesToken)
                        .param("search", "Chair"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Ergonomic Chair"))
                .andExpect(jsonPath("$.content[0].count").value(15));
    }

    @Test
    @DisplayName("E2E: Sales user is forbidden from creating products (403)")
    void salesUser_CannotCreateProduct() throws Exception {
        CreateProductRequest createRequest = new CreateProductRequest();
        createRequest.setName("Unauthorized Desk");
        createRequest.setSku("DSK-001");
        createRequest.setPrice(BigDecimal.valueOf(299.99));
        createRequest.setCount(5);

        MockMultipartFile productPart = new MockMultipartFile(
                "product", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(createRequest)
        );

        mockMvc.perform(multipart("/api/v1/products")
                        .file(productPart)
                        .header("Authorization", salesToken))
                .andExpect(status().isForbidden());
    }
}