package com.budgetwise.finance;
import com.budgetwise.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name="budgets",uniqueConstraints=@UniqueConstraint(name="uq_budget_period",columnNames={"user_id","period","start_date"}),indexes=@Index(name="idx_budget_owner_date",columnList="user_id,start_date"))
public class Budget {
 public enum Period { WEEKLY, MONTHLY }
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) User owner;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) Period period;
 @Column(name="start_date",nullable=false) LocalDate startDate;
 @Column(name="end_date",nullable=false) LocalDate endDate;
 @Positive @Column(name="limit_amount",nullable=false,precision=14,scale=2) BigDecimal limitAmount;
 @Column(name="dismissed_level",nullable=false) int dismissedLevel;
 protected Budget() {}
}
