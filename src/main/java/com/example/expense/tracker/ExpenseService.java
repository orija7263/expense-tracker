package com.example.expense.tracker;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {

    private static final double CONFIDENCE_THRESHOLD = 0.5;

    private final ExpenseRepository expenseRepository;
    private final MlClient mlClient;

    //spring automatically passes in the repository and the ML client (dependency injection)
    public ExpenseService(ExpenseRepository expenseRepository, MlClient mlClient) {
        this.expenseRepository = expenseRepository;
        this.mlClient = mlClient;
    }

    public List<Expense> getExpenses() {
        return expenseRepository.findAll();
    }

    public Expense addExpense(Expense expense) {
        //no category given? ask the ML service
        if (expense.getCategory() == null) {
            try{
            PredictResponse prediction = mlClient.predict(expense.getTitle());
            expense.setCategory(Category.valueOf(prediction.category()));
            expense.setNeedsReview(prediction.confidence() < CONFIDENCE_THRESHOLD);
        }catch(RuntimeException e)
            {
                expense.setCategory(Category.OTHER);
               expense.setNeedsReview(true);
            }
        }
        return expenseRepository.save(expense);
        //db assigns id
    }

    public Expense search(Long id) {
        return expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
    }

    public Expense updateExpense(Long id, Expense expense) {
        if (!expenseRepository.existsById(id)) {
            throw new ExpenseNotFoundException(id);
        }
        expense.setId(id);
        return expenseRepository.save(expense);
    }

    public Expense deleteExpense(Long id) {
        Expense existing = expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expenseRepository.deleteById(id);
        return existing;
    }

    public List<Expense> getExpensesByCategory(Category category) {
        return expenseRepository.findByCategory(category);
    }
    public List<Expense> getExpensesNeedingReview() {
        return expenseRepository.findByNeedsReviewTrue();
    }
}