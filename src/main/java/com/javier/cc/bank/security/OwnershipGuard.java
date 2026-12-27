package com.javier.cc.bank.security;

import com.javier.cc.bank.models.Account;
import com.javier.cc.bank.models.Customer;
import com.javier.cc.bank.repositories.AccountRepository;
import com.javier.cc.bank.repositories.CustomerRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component("ownershipGuard")
public class OwnershipGuard {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public OwnershipGuard(CustomerRepository customerRepository, AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    // Comprueba si el usuario del JWT corresponde al cliente {customerId}
    public boolean isCustomerOwner(Long customerId, Authentication authentication) {
        String username = extractUsername(authentication);
        if (username == null || customerId == null) {
            return false;
        }
        return customerRepository.findById(customerId)
                .map(Customer::getUserName)
                .map(username::equals)
                .orElse(false);
    }

    // Útil para endpoints tipo /account/{id}
    public boolean isAccountOwner(Long accountId, Authentication authentication) {
        String username = extractUsername(authentication);
        if (username == null || accountId == null) {
            return false;
        }
        return accountRepository.findById(accountId)
                .map(Account::getCustomer)
                .map(Customer::getUserName)
                .map(username::equals)
                .orElse(false);
    }

    private String extractUsername(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            // Ajusta al claim que use tu token: "preferred_username", "sub", "email", etc.
            String preferred = jwt.getClaimAsString("preferred_username");
            return (preferred != null && !preferred.isBlank()) ? preferred : jwt.getSubject();
        }
        return authentication.getName();
    }
}