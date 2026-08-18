package org.inventory.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.inventory.InventoryApplication;
import org.inventory.dto.request.CreateUserRequest;
import org.inventory.dto.request.LoginRequest;
import org.inventory.dto.request.UserStatusRequest;
import org.inventory.dto.response.AuthResponse;
import org.inventory.entity.Role;
import org.inventory.entity.User;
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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = InventoryApplication.class)
@ActiveProfiles("test")
@Transactional
public class AuthFlowE2ETest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        userRepository.deleteAll();
    }

    @Test
    @DisplayName("E2E: Login with correct credentials returns 200 OK and JWT token")
    void login_Success() throws Exception {
        User user = User.builder()
                .username("test_manager")
                .password(passwordEncoder.encode("Password@123"))
                .role(Role.OWNER)
                .enabled(true)
                .build();
        userRepository.save(user);

        LoginRequest loginRequest = new LoginRequest("test_manager", "Password@123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("test_manager"))
                .andExpect(jsonPath("$.role").value("OWNER"));
    }

    @Test
    @DisplayName("E2E: Login with incorrect password returns 401 Unauthorized")
    void login_WrongPassword_Fails() throws Exception {
        User user = User.builder()
                .username("test_manager")
                .password(passwordEncoder.encode("Password@123"))
                .role(Role.OWNER)
                .enabled(true)
                .build();
        userRepository.save(user);

        LoginRequest loginRequest = new LoginRequest("test_manager", "WrongPass@999");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("E2E: Login with disabled account returns 403 Forbidden")
    void login_DisabledAccount_Fails() throws Exception {
        User user = User.builder()
                .username("disabled_clerk")
                .password(passwordEncoder.encode("Password@123"))
                .role(Role.SALES_USER)
                .enabled(false)
                .build();
        userRepository.save(user);

        LoginRequest loginRequest = new LoginRequest("disabled_clerk", "Password@123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("E2E: Full User Lifecycle - Owner creates user, disables status, verifies login block")
    void fullUserLifecycleAndStatusEnforcementFlow() throws Exception {
        // 1. Seed Owner and authenticate
        User owner = User.builder()
                .username("system_owner")
                .password(passwordEncoder.encode("OwnerPass@123"))
                .role(Role.OWNER)
                .enabled(true)
                .build();
        userRepository.save(owner);

        LoginRequest ownerLogin = new LoginRequest("system_owner", "OwnerPass@123");
        MvcResult ownerAuthResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ownerLogin)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse ownerAuth = objectMapper.readValue(ownerAuthResult.getResponse().getContentAsString(), AuthResponse.class);
        String ownerToken = "Bearer " + ownerAuth.getToken();

        // 2. Owner creates new Sales User
        CreateUserRequest createUser = new CreateUserRequest("new_sales_rep", "SalesPass@123");
        MockMultipartFile userPart = new MockMultipartFile(
                "user", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(createUser)
        );

        MvcResult createResult = mockMvc.perform(multipart("/api/v1/users/sales-user")
                        .file(userPart)
                        .header("Authorization", ownerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("new_sales_rep"))
                .andExpect(jsonPath("$.role").value("SALES_USER"))
                .andExpect(jsonPath("$.enabled").value(true))
                .andReturn();

        Long createdUserId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // 3. Owner disables the user
        UserStatusRequest statusRequest = new UserStatusRequest(false);
        mockMvc.perform(patch("/api/v1/users/" + createdUserId + "/status")
                        .header("Authorization", ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        // 4. Verify disabled user cannot log in
        LoginRequest disabledLogin = new LoginRequest("new_sales_rep", "SalesPass@123");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disabledLogin)))
                .andExpect(status().isForbidden());
    }
}