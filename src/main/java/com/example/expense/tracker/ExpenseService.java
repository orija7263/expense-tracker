package com.example.expense.tracker;
 import org.springframework.stereotype.Service;

 import java.math.BigDecimal;
 import java.time.LocalDate;
 import java.util.ArrayList;
 import java.util.List;

 import static com.example.expense.tracker.Category.FOOD;
 import static com.example.expense.tracker.Category.TRANSPORT;

@Service
public class ExpenseService
 {
     private List<Expense> expenses = new ArrayList<>();
     private Long nextId=3L;


 public Expense addExpense(Expense expense) {
     expense.setId(nextId);
     nextId++;

     expenses.add(expense);

     return expense;
 }
     public Expense search(Long id) {
         //make a loop to check if the varaiable we are checking (current_expense)is equal to the id that is path varaible
         for (int i = 0; i < expenses.size(); i++) {
             Expense currentExpenses = expenses.get(i);
             if (currentExpenses.getId().equals(id)) {
                 return currentExpenses;
             }

         }
         return null;

     }
     public Expense updateExpense(Long id,  Expense expense) {
         for (int i = 0; i < expenses.size(); i++) {
             if (expenses.get(i).getId().equals(id)){
                 expense.setId(id);

                 expenses.set(i, expense);
                 return expense;
             }
         }
         return null;
     }
     public Expense deleteExpense(Long id) {
         for (int i = 0; i < expenses.size(); i++) {
             if (expenses.get(i).getId().equals(id) ){
                 Expense deleteExpenses = expenses.get(i);
                 expenses.remove(i);

                 return deleteExpenses;
             }
         }
         return null;
     }
     public List<Expense> getExpenses() {


         return expenses;
     }

     public ExpenseService()
     {
         Expense food = new Expense(1L, "Tacobell",new BigDecimal(17.5), Category.FOOD, LocalDate.parse("2004-10-30"));
         Expense transport = new Expense(2L, "Uber", new BigDecimal(16), Category.TRANSPORT, LocalDate.parse("2026-06-30"));
         expenses.add(food);
         expenses.add(transport);
     }
 }
