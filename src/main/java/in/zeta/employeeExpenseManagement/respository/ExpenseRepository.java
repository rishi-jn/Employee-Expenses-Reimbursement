package in.zeta.employeeExpenseManagement.respository;


import in.zeta.employeeExpenseManagement.model.Expense;
import in.zeta.employeeExpenseManagement.projection.MonthlyTotalView;
import in.zeta.employeeExpenseManagement.projection.TypeBreakdownView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUserEmail(String email);
    Expense findByIdAndUserEmail(Long id, String email);
        // Monthly totals for a single user
        @Query(value = """
        SELECT to_char(date, 'YYYY-MM') AS month, COALESCE(SUM(amount),0) AS total
        FROM expense
        WHERE user_email = :email
          AND date >= COALESCE(:startDate, date)
          AND date <= COALESCE(:endDate, date)
          AND (:expenseType IS NULL OR expense_type = :expenseType)
        GROUP BY month
        ORDER BY month
        """, nativeQuery = true)
        List<MonthlyTotalView> findMonthlyTotalsByUser(@Param("email") String email,
                                                       @Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate,
                                                       @Param("expenseType") String expenseType);

        // Type breakdown for a single user
        @Query(value = """
        SELECT expense_type AS type, COALESCE(SUM(amount),0) AS total, COUNT(*) AS cnt
        FROM expense
        WHERE user_email = :email
          AND date >= COALESCE(:startDate, date)
          AND date <= COALESCE(:endDate, date)
          AND (:expenseType IS NULL OR expense_type = :expenseType)
        GROUP BY expense_type
        """, nativeQuery = true)
        List<TypeBreakdownView> findTypeBreakdownByUser(@Param("email") String email,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate,
                                                        @Param("expenseType") String expenseType);

        // Admin: monthly totals across all users
        @Query(value = """
        SELECT to_char(date, 'YYYY-MM') AS month, 
               COALESCE(SUM(amount),0) AS total
        FROM expense
        WHERE date >= COALESCE(:startDate, date)
          AND date <= COALESCE(:endDate, date)
        GROUP BY month
        ORDER BY month
        """, nativeQuery = true)
        List<MonthlyTotalView> findMonthlyTotalsAll(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

        // Admin: type breakdown across all users
        @Query(value = """
        SELECT expense_type AS type, COALESCE(SUM(amount),0) AS total, COUNT(*) AS cnt
        FROM expense
        WHERE date >= COALESCE(:startDate, date)
          AND date <= COALESCE(:endDate, date)
        GROUP BY expense_type
        """, nativeQuery = true)
        List<TypeBreakdownView> findTypeBreakdownAll(@Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

        // Total amount for a user in range
        @Query(value = """
            SELECT COALESCE(SUM(amount),0) 
            FROM expense
            WHERE user_email = :email
            AND date >= COALESCE(:startDate, date)
            AND date <= COALESCE(:endDate, date)
            AND (:expenseType IS NULL OR expense_type = :expenseType)
            """, nativeQuery = true)
        Double findTotalAmountByUser(@Param("email") String email,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate,
                                     @Param("expenseType") String expenseType);

        // Total amount overall (admin)
        @Query(value = """
        SELECT COALESCE(SUM(amount),0) FROM expense
        WHERE date >= COALESCE(:startDate, date)
          AND date <= COALESCE(:endDate, date)
        """, nativeQuery = true)
        Double findTotalAmountAll(@Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);
    }
