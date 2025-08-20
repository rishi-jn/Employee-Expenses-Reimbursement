package in.zeta.employeeExpenseManagement.controllers;

import in.zeta.employeeExpenseManagement.controller.AuthController;
import in.zeta.employeeExpenseManagement.dto.AuthResponse;
import in.zeta.employeeExpenseManagement.dto.LoginRequest;
import in.zeta.employeeExpenseManagement.dto.RegisterRequest;
import in.zeta.employeeExpenseManagement.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

class AuthControllerTest {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        authController = new AuthController();
        ReflectionTestUtils.setField(authController, "authService", authService);
    }

    @Test
    void testRegister() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("secret");
        doNothing().when(authService).register(request);
        ResponseEntity<?> response = authController.register(request);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User registered successfully", response.getBody());
        verify(authService, times(1)).register(request);
    }

    @Test
    void testLogin() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("secret");
        AuthResponse mockResponse = AuthResponse.builder()
                .token("jwt-token")
                .build();
        when(authService.login(request)).thenReturn(mockResponse);
        ResponseEntity<AuthResponse> response = authController.login(request);
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("jwt-token", response.getBody().getToken());
        ArgumentCaptor<LoginRequest> captor = ArgumentCaptor.forClass(LoginRequest.class);
        verify(authService, times(1)).login(captor.capture());
        assertEquals("test@example.com", captor.getValue().getEmail());
        assertEquals("secret", captor.getValue().getPassword());
    }
}
