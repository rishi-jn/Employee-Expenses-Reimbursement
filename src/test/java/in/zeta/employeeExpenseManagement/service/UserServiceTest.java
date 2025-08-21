package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.UserDTO;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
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
    public void testGetCurrentUser_success() {
        User mockUser = CommonObjectUtils.getDefaultUser();

        when(authentication.getPrincipal()).thenReturn(mockUser);

        UserDTO currentUser = userService.getCurrentUser();

        assertNotNull(currentUser);
        assertEquals(mockUser.getId(), currentUser.getId());
        assertEquals(mockUser.getFirstName(), currentUser.getFirstName());
        assertEquals(mockUser.getLastName(), currentUser.getLastName());
        assertEquals(mockUser.getEmail(), currentUser.getEmail());
        assertEquals(mockUser.getEmployeeId(), currentUser.getEmployeeId());
        assertEquals(mockUser.getRole(), currentUser.getRole());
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
