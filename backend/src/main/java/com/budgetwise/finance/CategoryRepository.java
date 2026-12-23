package com.budgetwise.finance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CategoryRepository extends JpaRepository<Category,Long>{
 List<Category> findByOwner_IdOrderByNameAsc(Long userId);
 Optional<Category> findByIdAndOwner_Id(Long id,Long userId);
 boolean existsByOwner_IdAndNameIgnoreCase(Long userId,String name);
 long countByOwner_Id(Long userId);
}
