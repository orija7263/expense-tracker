package com.example.expense.tracker;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// REST endpoints for creating, reading, updating, and deleting expenses.
@RestController

public class ExpenseController {

    private final ExpenseService expenseService;
    public ExpenseController(ExpenseService expenseService)
    {
        this.expenseService = expenseService;
    }

    @GetMapping("/expenses/{id}")
            public Expense search(@PathVariable Long id)
    {
        return expenseService.search(id);
    }
    // Create a new expense. Spring turns the JSON body into an Expense,
    // @Valid checks the rules, and the service saves it to the database (201 Created).
    @PostMapping("/expenses") @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(@Valid @RequestBody Expense expense)
    {

        return expenseService.addExpense(expense);
    }

    @GetMapping("/expenses")
    public List<Expense> getExpenses(@RequestParam (required=false)Category category){
        if (category == null){
            return expenseService.getExpenses();
        }
        return expenseService.getExpensesByCategory(category);
    }
    @GetMapping("/expenses/review")
    public List<Expense> getExpensesNeedingReview() {
        return expenseService.getExpensesNeedingReview();
    }

    @PutMapping("/expenses/{id}")
public Expense updateExpense(@PathVariable Long id,@Valid @RequestBody Expense expense)

    {
        return expenseService.updateExpense(id,expense);
    }

    @DeleteMapping("/expenses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long id)
    {
       expenseService.deleteExpense(id);
    }

}
