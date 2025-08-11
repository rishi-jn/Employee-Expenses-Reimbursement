package in.zeta.employeeExpenseManagement.respository;


import in.zeta.employeeExpenseManagement.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUserEmail(String email);
    Expense findByIdAndUserEmail(Long id, String email);
}
