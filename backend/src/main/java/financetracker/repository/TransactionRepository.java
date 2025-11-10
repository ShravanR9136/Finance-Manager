package financetracker.repository;

import financetracker.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Fixed query method - remove the custom query that might be causing issues
    List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate);

    // Simple query for expenses
    @Query("SELECT t FROM Transaction t WHERE t.category.type = 'EXPENSE' AND t.date BETWEEN :startDate AND :endDate")
    List<Transaction> findExpensesByDateBetween(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);
}