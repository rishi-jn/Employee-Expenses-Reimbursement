package in.zeta.employeeExpenseManagement.service;

import in.zeta.employeeExpenseManagement.Utility.JwtUtil;
import in.zeta.employeeExpenseManagement.dto.AuthResponse;
import in.zeta.employeeExpenseManagement.dto.LoginRequest;
import in.zeta.employeeExpenseManagement.dto.RegisterRequest;
import in.zeta.employeeExpenseManagement.exception.InvalidPasswordException;
import in.zeta.employeeExpenseManagement.model.User;
import in.zeta.employeeExpenseManagement.respository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    public void register(RegisterRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        validatePassword(request.getPassword());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setEmployeeId(request.getEmployeeId());
        user.setRole(request.getRole());
        userRepo.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token);
    }

    public void validatePassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (!password.matches(regex)) {
            throw new InvalidPasswordException(
                    "Password does not meet the required criteria"
            );
        }
    }
}

