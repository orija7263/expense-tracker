package com.example.expense.tracker;
 import org.springframework.stereotype.Service;

 import java.math.BigDecimal;
 import java.time.LocalDate;
 import java.util.ArrayList;
 import java.util.List;
 import java.util.Optional;


@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;

    //spring automatically passes in the repository (dependency injection)
    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getExpenses() {
        return expenseRepository.findAll();
    }

    public Expense addExpense(Expense expense) {
        return expenseRepository.save(expense);
        //db assigns id
    }

    public Expense search(Long id) {
        return expenseRepository.findById(id).orElse(null);
    }

    public Expense updateExpense(Long id, Expense expense) {
        if (!expenseRepository.existsById(id)) {
            return null;
        }
        expense.setId(id);                         
        return expenseRepository.save(expense);    
    }

    public Expense deleteExpense(Long id) {
        Optional<Expense> existing = expenseRepository.findById(id);
        if (existing.isEmpty()) {
            return null;
        }
        expenseRepository.deleteById(id);
        return existing.get();
    }
}