package in.zeta.employeeExpenseManagement.token;

import in.zeta.employeeExpenseManagement.utility.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider implements TokenProvider {

    private final JwtUtil jwtUtil;

    @Autowired
    public JwtTokenProvider(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public String generateToken(String subject) {
        return jwtUtil.generateToken(subject);
    }
}

