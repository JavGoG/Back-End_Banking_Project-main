package com.javier.cc.bank.controllers;

import com.javier.cc.bank.models.Account;
import com.javier.cc.bank.models.Customer;
import com.javier.cc.bank.repositories.AccountRepository;
import com.javier.cc.bank.repositories.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController // Expone los métodos como endpoints REST que devuelven JSON
public class AccountController {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Autowired // Inyección de dependencias por constructor
    public AccountController(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    // Lista todas las cuentas (conviene restringir a ADMIN o filtrar por titular en producción)
    @GetMapping(value = "/accounts")
    public ResponseEntity<List<Account>> getAccounts() {
        List<Account> accounts = accountRepository.findAll();
        return new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    // Permite leer una cuenta solo si el JWT tiene rol ADMIN o es propietario de la cuenta
    @PreAuthorize("hasRole('ADMIN') or @ownershipGuard.isAccountOwner(#id, authentication)")
    @GetMapping("/account/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable Long id) {
        return accountRepository.findById(id)
                .map(account -> ResponseEntity.ok(account))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crea una nueva cuenta y devuelve 201 Created
    @PostMapping("/account")
    public ResponseEntity<Account> postAccount(@RequestBody Account account) {
        Account savedAccount = accountRepository.save(account);
        return new ResponseEntity<>(savedAccount, HttpStatus.CREATED);
    }

    // Actualiza número y tipo de una cuenta existente (pendiente añadir @PreAuthorize de titularidad/ADMIN)
    @PutMapping(value = "/account/{id}")
    public ResponseEntity<Account> putAccount(@RequestBody Account account, @PathVariable Long id) {
        Optional<Account> optionalAccount = accountRepository.findById(id);
        if (optionalAccount.isPresent()) {
            Account accountToUpdate = optionalAccount.get();
            accountToUpdate.setNumber(account.getNumber());
            accountToUpdate.setType(account.getType()); // Revisa que Account.setType asigne a this.typeAccount
            accountRepository.save(accountToUpdate); // Persiste los cambios en PostgreSQL
            return new ResponseEntity<>(accountToUpdate, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Elimina una cuenta si existe (pendiente añadir @PreAuthorize de titularidad/ADMIN)
    @DeleteMapping(value = "/account/{id}")
    public ResponseEntity<Long> deleteAccount(@PathVariable Long id) {
        if (accountRepository.existsById(id)) {
            accountRepository.deleteById(id);
            return new ResponseEntity<>(id, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Busca clientes por filtros opcionales o, si no hay filtros, por id (revisar: aquí usa id como customer.id)
    @GetMapping(value = "/account/{id}/customer")
    public ResponseEntity<List<Customer>> getCustomerForAccount(
            @PathVariable Long id,
            @RequestParam(name = "userName", required = false) String userName,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "address", required = false) String address,
            @RequestParam(name = "name", required = false) String name) {
        if (name != null) {
            if (email != null) {
                if (address != null) {
                    if (userName != null) {
                        return new ResponseEntity<>(
                                customerRepository.findByNameAndEmailAndUserNameAndAddress(name, email, userName, address),
                                HttpStatus.OK);
                    }
                    return new ResponseEntity<>(
                            customerRepository.findByNameAndEmailAndUserName(name, email, userName),
                            HttpStatus.OK);
                }
                return new ResponseEntity<>(
                        customerRepository.findByNameAndEmail(name, email),
                        HttpStatus.OK);
            }
            return new ResponseEntity<>(customerRepository.findByName(name), HttpStatus.OK);
        }

        return new ResponseEntity<>(customerRepository.findAllById(Collections.singleton(id)), HttpStatus.OK);
    }

    // Filtra cuentas por tipo (SAVINGS, MARKET, BROKERAGE) o devuelve todas si es nulo
    @GetMapping(value = "/accounts/type/{typeAccount}")
    public ResponseEntity<List<Account>> getAccountsByType(@PathVariable("typeAccount") Account.TypeAccount typeAccount) {
        if (typeAccount != null) {
            return new ResponseEntity<>(accountRepository.findAllByTypeAccount(typeAccount), HttpStatus.OK);
        }
        return ResponseEntity.ok(accountRepository.findAll());
    }

    // Busca cuentas por número exacto o devuelve todas si no se envía el parámetro
    @GetMapping(value = "/account/number")
    public ResponseEntity<List<Account>> getAccountByNumber(@RequestParam(value = "number", required = false) Long number) {
        if (number != null) {
            return new ResponseEntity<>(accountRepository.findAllByNumber(number), HttpStatus.OK);
        }
        return ResponseEntity.ok(accountRepository.findAll());
    }
}