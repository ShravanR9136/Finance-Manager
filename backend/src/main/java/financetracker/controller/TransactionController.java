package financetracker.controller;

import financetracker.model.Transaction;
import financetracker.model.Category;
import financetracker.repository.TransactionRepository;
import financetracker.repository.CategoryRepository;
import financetracker.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TransactionService transactionService;

    // Transaction endpoints
    @GetMapping("/transactions")
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @PostMapping("/transactions")
    public Transaction createTransaction(@RequestBody Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    @PutMapping("/transactions/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable Long id,
                                                         @RequestBody Transaction transactionDetails) {
        Optional<Transaction> transaction = transactionRepository.findById(id);
        if (transaction.isPresent()) {
            Transaction updatedTransaction = transaction.get();
            updatedTransaction.setAmount(transactionDetails.getAmount());
            updatedTransaction.setDescription(transactionDetails.getDescription());
            updatedTransaction.setDate(transactionDetails.getDate());
            updatedTransaction.setCategory(transactionDetails.getCategory());
            return ResponseEntity.ok(transactionRepository.save(updatedTransaction));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id) {
        if (transactionRepository.existsById(id)) {
            transactionRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Category endpoints
    @GetMapping("/categories")
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Dashboard endpoints
    @GetMapping("/dashboard/summary")
    public Map<String, Object> getDashboardSummary() {
        return transactionService.getDashboardSummary();
    }

    @GetMapping("/dashboard/spending-by-category")
    public Map<String, Double> getSpendingByCategory() {
        return transactionService.getSpendingByCategory();
    }
}