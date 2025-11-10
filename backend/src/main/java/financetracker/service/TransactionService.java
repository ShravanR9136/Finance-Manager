package financetracker.service;

import financetracker.model.Transaction;
import financetracker.model.TransactionType;
import financetracker.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    public Map<String, Object> getDashboardSummary() {
        try {
            LocalDate startDate = LocalDate.now().withDayOfMonth(1);
            LocalDate endDate = LocalDate.now();

            List<Transaction> allTransactions = transactionRepository.findByDateBetween(startDate, endDate);

            double totalIncome = allTransactions.stream()
                    .filter(t -> t.getCategory().getType() == TransactionType.INCOME)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            double totalExpenses = allTransactions.stream()
                    .filter(t -> t.getCategory().getType() == TransactionType.EXPENSE)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            double balance = totalIncome - totalExpenses;

            Map<String, Object> summary = new HashMap<>();
            summary.put("totalBalance", balance);
            summary.put("totalIncome", totalIncome);
            summary.put("totalExpenses", totalExpenses);

            return summary;

        } catch (Exception e) {
            // Return default values if there's an error
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalBalance", 0.0);
            summary.put("totalIncome", 0.0);
            summary.put("totalExpenses", 0.0);
            return summary;
        }
    }

    public Map<String, Double> getSpendingByCategory() {
        try {
            LocalDate startDate = LocalDate.now().withDayOfMonth(1);
            LocalDate endDate = LocalDate.now();

            List<Transaction> allTransactions = transactionRepository.findByDateBetween(startDate, endDate);

            Map<String, Double> categorySpending = new HashMap<>();

            for (Transaction transaction : allTransactions) {
                if (transaction.getCategory().getType() == TransactionType.EXPENSE) {
                    String categoryName = transaction.getCategory().getName();
                    double currentAmount = categorySpending.getOrDefault(categoryName, 0.0);
                    categorySpending.put(categoryName, currentAmount + transaction.getAmount());
                }
            }

            return categorySpending;

        } catch (Exception e) {
            // Return empty map if there's an error
            return new HashMap<>();
        }
    }
}
