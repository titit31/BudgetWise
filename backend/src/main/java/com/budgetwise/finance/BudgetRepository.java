package com.budgetwise.finance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import java.time.LocalDate;
import java.util.*;
public interface BudgetRepository extends JpaRepository<Budget,Long>{
 Optional<Budget> findByIdAndOwner_Id(Long id,Long userId);
 Optional<Budget> findByOwner_IdAndPeriodAndStartDate(Long userId,Budget.Period period,LocalDate start);
 Page<Budget> findByOwner_IdOrderByStartDateDescIdDesc(Long userId,Pageable page);
 List<Budget> findByOwner_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long userId,LocalDate end,LocalDate start);
}
