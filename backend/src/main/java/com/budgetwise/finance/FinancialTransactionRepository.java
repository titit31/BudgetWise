package com.budgetwise.finance;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction,Long>{
 Optional<FinancialTransaction> findByIdAndOwner_Id(Long id,Long userId);
 Optional<FinancialTransaction> findByOwner_IdAndRequestId(Long userId,String requestId);
 @Query("select t from FinancialTransaction t where t.owner.id=:owner and t.transactionDate between :start and :end and (:category is null or t.category.id=:category) order by t.transactionDate desc,t.id desc")
 Page<FinancialTransaction> history(@Param("owner") Long owner,@Param("start") LocalDate start,@Param("end") LocalDate end,@Param("category") Long category,Pageable page);
 @Query("select t.type, sum(t.amount) from FinancialTransaction t where t.owner.id=:owner and t.transactionDate between :start and :end and (:category is null or t.category.id=:category) group by t.type")
 List<Object[]> totals(@Param("owner") Long owner,@Param("start") LocalDate start,@Param("end") LocalDate end,@Param("category") Long category);
 @Query("select t.category.name, sum(t.amount) from FinancialTransaction t where t.owner.id=:owner and t.transactionDate between :start and :end and t.type=:type and (:category is null or t.category.id=:category) group by t.category.name order by sum(t.amount) desc")
 List<Object[]> categoryTotals(@Param("owner") Long owner,@Param("start") LocalDate start,@Param("end") LocalDate end,@Param("category") Long category,@Param("type") FinancialTransaction.Type type);
 @Query("select t.transactionDate, sum(t.amount) from FinancialTransaction t where t.owner.id=:owner and t.transactionDate between :start and :end and t.type=:type and (:category is null or t.category.id=:category) group by t.transactionDate order by t.transactionDate")
 List<Object[]> dailyTotals(@Param("owner") Long owner,@Param("start") LocalDate start,@Param("end") LocalDate end,@Param("category") Long category,@Param("type") FinancialTransaction.Type type);
}
