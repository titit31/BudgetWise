package com.budgetwise.service;
import com.budgetwise.entity.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
public final class BudgetWisePrincipal extends org.springframework.security.core.userdetails.User {
    private final String credentialRevision;
    public BudgetWisePrincipal(User user) {
        super(user.getEmail(), user.getPassword() == null ? "" : user.getPassword(),
              user.isEnabled() && AccountManagementService.hasPassword(user), true, true, true,
              List.of(new SimpleGrantedAuthority(user.getRole().name())));
        credentialRevision = user.getCredentialRevision();
    }
    public String getCredentialRevision() { return credentialRevision; }
}
