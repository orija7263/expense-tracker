package com.example.expense.tracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
    class ExpenseServiceTest {

    @Mock
    ExpenseRepository expenseRepository;

    @Mock
    private MlClient mlClient;

    @InjectMocks
    ExpenseService expenseService;

    @Test
    void search_whenExpenseDoesNotExist_throwsNotFound() {
        // Arrange: fake repo finds nothing for id 999
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        // Act + Assert: calling search(999) should throw
        assertThrows(ExpenseNotFoundException.class, () -> expenseService.search(999L));
    }

    @Test
    void search_whenExpenseExists_returnsExpense() {
        Expense expense = new Expense();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        Expense result = expenseService.search(1L);
        assertEquals(expense, result);
    }

    @Test
    void deleteExpense_whenExists_callsDeleteById() {
        Expense expense = new Expense();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        expenseService.deleteExpense(1L);
        verify(expenseRepository).deleteById(1L);
    }

    @Test
    void addExpense_returnsSavedExpense() {
        Expense expense = new Expense();
        expense.setCategory(Category.FOOD);

        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result = expenseService.addExpense(expense);
        assertEquals(expense, result);
    }

    @Test
    void updateExpense_WhenNotFound_throwsException() {
        when(expenseRepository.existsById(5L)).thenReturn(false);
        Expense expense = new Expense();
        assertThrows(ExpenseNotFoundException.class, () -> expenseService.updateExpense(5L, expense));
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void getExpenseByCategory_returnsListofExpense() {
        List<Expense> expenses = List.of(new Expense(), new Expense());
        when(expenseRepository.findByCategory(Category.FOOD)).thenReturn(expenses);
        List<Expense> result = expenseService.getExpensesByCategory(Category.FOOD);
        assertEquals(expenses, result);
    }

    @Test
    void addExpense_noCategory_confidentPrediction_setsCategory() {
        Expense expense = new Expense();
        expense.setTitle("uber trip");
        when(mlClient.predict("uber trip")).thenReturn(new PredictResponse("TRANSPORTATION", 0.97));
        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result = expenseService.addExpense(expense);

        assertEquals(Category.TRANSPORTATION, result.getCategory());
        assertFalse(result.isNeedsReview());
    }

    @Test
    void addExpense_noCategory_lowConfidence_flagsForReview() {
        Expense expense = new Expense();
        expense.setTitle("victoria s secret");
        when(mlClient.predict("victoria s secret")).thenReturn(new PredictResponse("FOOD", 0.38));
        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result = expenseService.addExpense(expense);

        assertEquals(Category.FOOD, result.getCategory());
        assertTrue(result.isNeedsReview());
    }

    @Test
    void addExpense_mlServiceFails_fallsBackToOther() {
        Expense expense = new Expense();
        expense.setTitle("uber trip");
        when(mlClient.predict("uber trip")).thenThrow(new RuntimeException("ML service down"));
        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result = expenseService.addExpense(expense);

        assertEquals(Category.OTHER, result.getCategory());
        assertTrue(result.isNeedsReview());
        verify(expenseRepository).save(expense);
    }
}


