package in.zeta.employeeExpenseManagement.token;

public interface TokenProvider {
    String generateToken(String subject);
}
