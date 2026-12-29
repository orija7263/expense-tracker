package com.example.expense.tracker;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;



public interface ExpenseRepository extends JpaRepository<Expense,Long>
{
    List<Expense> findByCategory(Category category);
    List<Expense> findByNeedsReviewTrue();
}
