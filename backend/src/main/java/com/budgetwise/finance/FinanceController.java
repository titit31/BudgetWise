package com.budgetwise.finance;
import com.budgetwise.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import static com.budgetwise.finance.FinanceDtos.*;
@RestController @RequestMapping("/api/finance") @PreAuthorize("hasRole('STUDENT')")
public class FinanceController {
 private final FinanceService service;
 public FinanceController(FinanceService service){this.service=service;}
 private <T> ApiResponse<T> ok(T data){return ApiResponse.success("Success",data);}
 @GetMapping("/categories") public ApiResponse<?> categories(Authentication a){return ok(service.categories(a));}
 @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED) public ApiResponse<?> category(Authentication a,@Valid @RequestBody CategoryRequest r){return ok(service.createCategory(a,r));}
 @GetMapping("/transactions") public ApiResponse<?> history(Authentication a,@RequestParam(defaultValue="1900-01-01") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam(defaultValue="9999-12-31") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end,@RequestParam(required=false) Long categoryId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return ok(service.history(a,start,end,categoryId,page,size));}
 @PostMapping("/transactions") @ResponseStatus(HttpStatus.CREATED) public ApiResponse<?> create(Authentication a,@Valid @RequestBody TransactionRequest r){return ok(service.create(a,r));}
 @PutMapping("/transactions/{id}") public ApiResponse<?> update(Authentication a,@PathVariable Long id,@Valid @RequestBody TransactionRequest r){return ok(service.update(a,id,r));}
 @DeleteMapping("/transactions/{id}") public ApiResponse<?> delete(Authentication a,@PathVariable Long id){service.delete(a,id);return ok(null);}
 @GetMapping("/budgets") public ApiResponse<?> budgets(Authentication a,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return ok(service.budgets(a,page,size));}
 @PostMapping("/budgets") @ResponseStatus(HttpStatus.CREATED) public ApiResponse<?> createBudget(Authentication a,@Valid @RequestBody BudgetRequest r){return ok(service.createBudget(a,r));}
 @PutMapping("/budgets/{id}") public ApiResponse<?> updateBudget(Authentication a,@PathVariable Long id,@Valid @RequestBody BudgetRequest r){return ok(service.updateBudget(a,id,r));}
 @DeleteMapping("/budgets/{id}") public ApiResponse<?> deleteBudget(Authentication a,@PathVariable Long id){service.deleteBudget(a,id);return ok(null);}
 @PostMapping("/budgets/{id}/dismiss") public ApiResponse<?> dismiss(Authentication a,@PathVariable Long id){return ok(service.dismiss(a,id));}
 @GetMapping("/balance") public ApiResponse<?> balance(Authentication a){return ok(service.balance(a));}
 @GetMapping("/summary") public ApiResponse<?> summary(Authentication a,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end,@RequestParam(required=false) Long categoryId){return ok(service.summary(a,start,end,categoryId));}
 @GetMapping("/exchange/quote") public ApiResponse<?> quote(@RequestParam String currency,@RequestParam BigDecimal amount){return ok(service.quote(currency,amount));}
 @PostMapping("/exchange/expenses") @ResponseStatus(HttpStatus.CREATED) public ApiResponse<?> convert(Authentication a,@Valid @RequestBody ConvertedExpenseRequest r){return ok(service.converted(a,r));}
}
