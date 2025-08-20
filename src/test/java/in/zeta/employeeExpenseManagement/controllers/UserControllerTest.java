package in.zeta.employeeExpenseManagement.controllers;

import in.zeta.employeeExpenseManagement.controller.UserController;
import in.zeta.employeeExpenseManagement.dto.UserDTO;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void testGetCurrentUser_Success() {
        UUID userId = UUID.randomUUID();
        UserDTO expectedUser = UserDTO.builder()
                .id(userId)
                .email("test@example.com")
                .role(Role.EMPLOYEE)
                .build();
        when(userService.getCurrentUser()).thenReturn(expectedUser);
        ResponseEntity<UserDTO> response = userController.getCurrentUser();
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedUser, response.getBody());
        verify(userService, times(1)).getCurrentUser();
    }

    @Test
    void testGetCurrentUser_NullUser() {
        when(userService.getCurrentUser()).thenReturn(null);
        ResponseEntity<UserDTO> response = userController.getCurrentUser();
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(userService, times(1)).getCurrentUser();
    }
}
