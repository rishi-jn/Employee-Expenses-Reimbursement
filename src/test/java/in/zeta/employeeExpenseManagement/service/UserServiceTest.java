package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.UserDTO;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
public class UserServiceTest {
    private UserService userService;
    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService();
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    public void testGetCurrentUser() {
        UUID userId = UUID.randomUUID();
        User mockUser = new User();
        mockUser.setId(userId);
        mockUser.setFirstName("John");
        mockUser.setLastName("Doe");
        mockUser.setEmail("john@gmail.com");
        mockUser.setEmployeeId("EMP123");
        mockUser.setRole(Role.EMPLOYEE);

        when(authentication.getPrincipal()).thenReturn(mockUser);

        UserDTO currentUser = userService.getCurrentUser();

        assertNotNull(currentUser);
        assertEquals(userId, currentUser.getId());
        assertEquals("John", currentUser.getFirstName());
        assertEquals("Doe", currentUser.getLastName());
        assertEquals("john@gmail.com", currentUser.getEmail());
        assertEquals("EMP123", currentUser.getEmployeeId());
        assertEquals(Role.EMPLOYEE, currentUser.getRole());
    }
    @Test
    public void testGetCurrentUserWhenNoUserAuthenticated() {
        when(authentication.getPrincipal()).thenReturn(null);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            userService.getCurrentUser();
        });

        assertEquals("No user is currently authenticated", exception.getMessage());
    }
}
