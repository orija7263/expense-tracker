package com.example.expense.tracker;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;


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
    //this class will handle API endpoints.

    //take an id from the URl, search the list, return the matching expense
    // client sends JSON,,,,spring converts the JSON int oan expense object and then you add new explense to the list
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
