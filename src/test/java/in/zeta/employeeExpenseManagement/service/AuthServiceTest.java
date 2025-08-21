package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.dto.AuthResponse;
import in.zeta.employeeExpenseManagement.dto.LoginRequest;
import in.zeta.employeeExpenseManagement.dto.RegisterRequest;
import in.zeta.employeeExpenseManagement.enums.Role;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import in.zeta.employeeExpenseManagement.token.JwtTokenProvider;
import in.zeta.employeeExpenseManagement.util.CommonObjectUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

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
    public void testRegisterUser_success() {
        RegisterRequest request = CommonObjectUtils.getDefaultRegisterRequest();
        User user = CommonObjectUtils.getDefaultUser();

        Mockito.when(userRepo.save(user)).thenReturn(user);

        authService.register(request);

        Mockito.verify(userRepo, Mockito.times(1)).save(Mockito.any(User.class));
    }
    @Test
    public void testLoginSuccess() {
        LoginRequest request = CommonObjectUtils.getDefaultLoginRequest();
        User user = CommonObjectUtils.getDefaultUser();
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
        LoginRequest request = CommonObjectUtils.getDefaultLoginRequest();

        Mockito.when(userRepo.findByEmail(request.getEmail())).thenReturn(java.util.Optional.empty());

       assertThrows(BadCredentialsException.class, () -> {
            authService.login(request);
        });

        Mockito.verify(userRepo, Mockito.times(1)).findByEmail(request.getEmail());
    }

    @Test
    public void testLoginInvalidPassword() {
        LoginRequest request = CommonObjectUtils.getDefaultLoginRequest();
        User user = CommonObjectUtils.getDefaultUser();
        user.setPassword("encodedPassword");

        Mockito.when(userRepo.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        Mockito.when(encoder.matches(request.getPassword(), "encodedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> {
            authService.login(request);
        });

        Mockito.verify(userRepo, Mockito.times(1)).findByEmail(request.getEmail());
        Mockito.verify(encoder, Mockito.times(1)).matches(request.getPassword(), "encodedPassword");
    }
}
