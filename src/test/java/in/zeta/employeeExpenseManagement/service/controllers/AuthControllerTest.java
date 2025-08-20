package in.zeta.employeeExpenseManagement.service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.service.AuthService;
import in.zeta.employeeExpenseManagement.dto.AuthResponse;
import in.zeta.employeeExpenseManagement.dto.LoginRequest;
import in.zeta.employeeExpenseManagement.dto.RegisterRequest;
import in.zeta.employeeExpenseManagement.controller.AuthController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(SpringExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        AuthController authController = new AuthController();
        ReflectionTestUtils.setField(authController, "authService", authService);

        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testRegister() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("password123")
                .employeeId("EMP001")
                .role(Role.EMPLOYEE)
                .build();

        Mockito.doNothing().when(authService).register(Mockito.any(RegisterRequest.class));

        mockMvc.perform(post("/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully"));

        Mockito.verify(authService).register(Mockito.any(RegisterRequest.class));
    }

    @Test
    void testLogin() throws Exception {
        LoginRequest request = new LoginRequest("john.doe@example.com", "password123");

        AuthResponse mockResponse = new AuthResponse("mockToken");
        Mockito.when(authService.login(Mockito.any(LoginRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(mockResponse)));

        Mockito.verify(authService).login(Mockito.any(LoginRequest.class));
    }
}
