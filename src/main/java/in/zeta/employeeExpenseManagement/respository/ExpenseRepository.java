package in.zeta.employeeExpenseManagement.respository;


import in.zeta.employeeExpenseManagement.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUserEmail(String email);
    Expense findByIdAndUserEmail(Long id, String email);

    // Monthly totals for a single user
    @Query(value = """
        SELECT to_char(date, 'YYYY-MM') AS month, COALESCE(SUM(amount),0) AS total
        FROM expense
        WHERE user_email = :email
          AND (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        GROUP BY month
        ORDER BY month
        """, nativeQuery = true)
    List<Object[]> findMonthlyTotalsByUser(@Param("email") String email,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    // Type breakdown for a single user
    @Query(value = """
        SELECT expense_type AS type, COALESCE(SUM(amount),0) AS total, COUNT(*) AS cnt
        FROM expense
        WHERE user_email = :email
          AND (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        GROUP BY expense_type
        """, nativeQuery = true)
    List<Object[]> findTypeBreakdownByUser(@Param("email") String email,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    // Admin: monthly totals across all users
    @Query(value = """
        SELECT to_char(date, 'YYYY-MM') AS month, COALESCE(SUM(amount),0) AS total
        FROM expense
        WHERE (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        GROUP BY month
        ORDER BY month
        """, nativeQuery = true)
    List<Object[]> findMonthlyTotalsAll(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    // Admin: type breakdown across all users
    @Query(value = """
        SELECT expense_type AS type, COALESCE(SUM(amount),0) AS total, COUNT(*) AS cnt
        FROM expense
        WHERE (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        GROUP BY expense_type
        """, nativeQuery = true)
    List<Object[]> findTypeBreakdownAll(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    // Total amount for a user in range
    @Query(value = """
        SELECT COALESCE(SUM(amount),0) FROM expense
        WHERE user_email = :email
          AND (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        """, nativeQuery = true)
    Double findTotalAmountByUser(@Param("email") String email,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    // Total amount overall (admin)
    @Query(value = """
        SELECT COALESCE(SUM(amount),0) FROM expense
        WHERE (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
        """, nativeQuery = true)
    Double findTotalAmountAll(@Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);
}
