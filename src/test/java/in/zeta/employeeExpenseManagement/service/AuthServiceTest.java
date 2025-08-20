package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.AuthResponse;
import in.zeta.employeeExpenseManagement.dto.LoginRequest;
import in.zeta.employeeExpenseManagement.dto.RegisterRequest;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import in.zeta.employeeExpenseManagement.token.JwtTokenProvider;
import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(SpringExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepo;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private JwtTokenProvider jwtUtil;

    private AuthService authService;

    @BeforeEach
    public void setUp() {
        authService = new AuthService(userRepo, encoder, jwtUtil);
    }

    @Test
    public void testRegisterUser() {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@gmail.com")
                .password("Password@123")
                .employeeId("EMP123")
                .role(Role.EMPLOYEE)
                .build();
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setEmployeeId(request.getEmployeeId());
        user.setRole(request.getRole());

        Mockito.when(userRepo.save(Mockito.any())).thenReturn(user);

        authService.register(request);

        Mockito.verify(userRepo, Mockito.times(1)).save(Mockito.any(User.class));
    }
    @Test
    public void testLoginSuccess() {
        LoginRequest request = new LoginRequest("john@gmail.com", "Password@123");
        User user = new User();
        user.setEmail("john@gmail.com");
        user.setPassword("encodedPassword");

        Mockito.when(userRepo.findByEmail("john@gmail.com")).thenReturn(java.util.Optional.of(user));
        Mockito.when(encoder.matches("Password@123", "encodedPassword")).thenReturn(true);
        Mockito.when(jwtUtil.generateToken("john@gmail.com")).thenReturn("jwtToken");

        AuthResponse response = authService.login(request);

        assertEquals("jwtToken", response.getToken());
        Mockito.verify(userRepo, Mockito.times(1)).findByEmail("john@gmail.com");
        Mockito.verify(encoder, Mockito.times(1)).matches("Password@123", "encodedPassword");
        Mockito.verify(jwtUtil, Mockito.times(1)).generateToken("john@gmail.com");
    }

    @Test
    public void testLoginInvalidEmail() {
        LoginRequest request = new LoginRequest("nonexistent@gmail.com", "Password@123");

        Mockito.when(userRepo.findByEmail("nonexistent@gmail.com")).thenReturn(java.util.Optional.empty());

       assertThrows(BadCredentialsException.class, () -> {
            authService.login(request);
        });

        Mockito.verify(userRepo, Mockito.times(1)).findByEmail("nonexistent@gmail.com");
    }

    @Test
    public void testLoginInvalidPassword() {
        LoginRequest request = new LoginRequest("john@gmail.com", "WrongPassword@123");
        User user = new User();
        user.setEmail("john@gmail.com");
        user.setPassword("encodedPassword");

        Mockito.when(userRepo.findByEmail("john@gmail.com")).thenReturn(java.util.Optional.of(user));
        Mockito.when(encoder.matches("WrongPassword@123", "encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> {
            authService.login(request);
        });

        Mockito.verify(userRepo, Mockito.times(1)).findByEmail("john@gmail.com");
        Mockito.verify(encoder, Mockito.times(1)).matches("WrongPassword@123", "encodedPassword");
    }
}
