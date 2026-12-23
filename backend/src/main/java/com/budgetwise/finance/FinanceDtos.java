package com.budgetwise.finance;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
public final class FinanceDtos {
 private FinanceDtos(){}
 public record CategoryRequest(@NotBlank @Size(max=60) String name){}
 public record CategoryView(Long id,String name,boolean defaultCategory){}
 public record TransactionRequest(@NotNull FinancialTransaction.Type type,@NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,@NotNull @Positive Long categoryId,@NotNull LocalDate transactionDate,@Size(max=250) String description,@Pattern(regexp="[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}") String requestId){}
 public record ConvertedExpenseRequest(@NotBlank @Pattern(regexp="[A-Z]{3}") String currency,@NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,@NotNull @Positive Long categoryId,@NotNull LocalDate transactionDate,@Size(max=250) String description,@Pattern(regexp="[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}") String requestId){}
 public record TransactionView(Long id,String type,BigDecimal amount,Long categoryId,String categoryName,LocalDate transactionDate,String description,BigDecimal originalAmount,String originalCurrency,BigDecimal exchangeRate,Instant rateUpdatedAt){}
 public record BudgetRequest(@NotNull Budget.Period period,@NotNull LocalDate startDate,@NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal limitAmount){}
 public record BudgetView(Long id,String period,LocalDate startDate,LocalDate endDate,BigDecimal limitAmount,BigDecimal spent,BigDecimal remaining,BigDecimal percentage,int alertLevel,boolean dismissed){}
 public record Total(BigDecimal income,BigDecimal expenses,BigDecimal balance){}
 public record CategoryTotal(String category,BigDecimal amount){}
 public record DailyTotal(LocalDate date,BigDecimal amount){}
 public record Summary(Total total,List<CategoryTotal> categories,List<DailyTotal> trend,List<TransactionView> recent,List<BudgetView> budgets,LocalDate start,LocalDate end){}
 public record PageView<T>(List<T> items,int page,int totalPages,long totalElements){}
 public record Quote(String currency,BigDecimal originalAmount,BigDecimal rate,BigDecimal phpAmount,Instant updatedAt){}
}
