package com.budgetwise.finance;
import com.budgetwise.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.*;
@Entity
@Table(name="financial_transactions",indexes=@Index(name="idx_finance_owner_date",columnList="user_id,transaction_date"),uniqueConstraints=@UniqueConstraint(name="uq_finance_request",columnNames={"user_id","request_id"}))
public class FinancialTransaction {
 public enum Type { INCOME, EXPENSE }
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) User owner;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="category_id",nullable=false) Category category;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=10) Type type;
 @Positive @Column(nullable=false,precision=14,scale=2) BigDecimal amount;
 @Column(name="transaction_date",nullable=false) LocalDate transactionDate;
 @Column(length=250,nullable=false) String description="";
 @Positive @Column(name="original_amount",precision=14,scale=2) BigDecimal originalAmount;
 @Column(name="original_currency",length=3) String originalCurrency;
 @Positive @Column(name="exchange_rate",precision=20,scale=10) BigDecimal exchangeRate;
 @Column(name="rate_updated_at") Instant rateUpdatedAt;
 @Column(name="request_id",length=36) String requestId;
 protected FinancialTransaction() {}
}
