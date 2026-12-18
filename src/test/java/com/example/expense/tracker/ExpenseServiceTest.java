package com.example.expense.tracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
    class ExpenseServiceTest {

        @Mock
        ExpenseRepository expenseRepository;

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
                void search_whenExpenseExists_returnsExpense()
        {
            Expense expense=new Expense();
            when (expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
            Expense result=expenseService.search(1L);
            assertEquals(expense,result);
        }
        @Test
         void deleteExpense_whenExists_callsDeleteById()
        {
            Expense expense=new Expense();
            when (expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
            expenseService.deleteExpense(1L);
            verify(expenseRepository).deleteById(1L);
        }
    }



