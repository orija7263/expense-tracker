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
        return expenseRepository.findById(id).orElseThrow(()-> new ExpenseNotFoundException(id));
    }

    public Expense updateExpense(Long id, Expense expense) {
        if (!expenseRepository.existsById(id)) {
            throw new ExpenseNotFoundException(id);
        }
        expense.setId(id);                         
        return expenseRepository.save(expense);    
    }

    public Expense deleteExpense(Long id) {
        Expense existing= expenseRepository.findById(id).orElseThrow(()-> new ExpenseNotFoundException(id));

        expenseRepository.deleteById(id);
        return existing;
    }
    public List<Expense> getExpensesByCategory(Category category)
    {
        return expenseRepository.findByCategory(category);
    }
}
