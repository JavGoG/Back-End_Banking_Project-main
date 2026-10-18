package com.javier.cc.bank.controllers;

import com.javier.cc.bank.models.Account;
import com.javier.cc.bank.models.Customer;
import com.javier.cc.bank.repositories.AccountRepository;
import com.javier.cc.bank.repositories.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
public class AccountController {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public AccountController(AccountRepository accountRepository, CustomerRepository customerRepository){
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping(value = "/accounts")
    public ResponseEntity<List<Account>> getAccounts(){
        List<Account> accounts = accountRepository.findAll();
        return new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    @GetMapping(value = "/account/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable Long id){
        Optional<Account> account = accountRepository.findById(id);
        return account.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/account")
    public ResponseEntity<Account> postAccount(@RequestBody Account account){
        Account savedAccount = accountRepository.save(account);
        return new ResponseEntity<>(savedAccount, HttpStatus.CREATED);
    }

    @PutMapping(value="/account/{id}")
    public ResponseEntity<Account> putAccount(@RequestBody Account account, @PathVariable Long id){
        Optional<Account> optionalAccount = accountRepository.findById(id);
        if (optionalAccount.isPresent()) {
            Account accountToUpdate = optionalAccount.get();
            accountToUpdate.setNumber(account.getNumber());
            accountToUpdate.setType(account.getType(account));
            accountRepository.save(accountToUpdate); // ¡Guardamos los cambios en la BD!
            return new ResponseEntity<>(accountToUpdate, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping(value="/account/{id}")
    public ResponseEntity<Long> deleteAccount(@PathVariable Long id){
        if (accountRepository.existsById(id)) {
            accountRepository.deleteById(id);
            return new ResponseEntity<>(id, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping(value="/account/{id}/customer")
    public ResponseEntity<List<Customer>> getCustomerForAccount(@PathVariable Long id,
                                                                @RequestParam(name = "userName", required = false) String userName,
                                                                @RequestParam(name = "email", required = false) String email,
                                                                @RequestParam(name = "address", required = false) String address,
                                                                @RequestParam(name = "name", required = false) String name) {
        if (name != null){
            if (email != null){
                if(address != null){
                    if(userName != null){
                        return new ResponseEntity<>(customerRepository.findByNameAndEmailAndUserNameAndAddress(name, email, userName, address), HttpStatus.OK);
                    }
                    return new ResponseEntity<>(customerRepository.findByNameAndEmailAndUserName(name, email, userName), HttpStatus.OK);
                }
                return new ResponseEntity<>(customerRepository.findByNameAndEmail(name, email), HttpStatus.OK);
            }
            return new ResponseEntity<>(customerRepository.findByName(name), HttpStatus.OK);
        }

        return new ResponseEntity<>(customerRepository.findAllById(Collections.singleton(id)), HttpStatus.OK);
    }

    @GetMapping(value = "/accounts/type/{typeAccount}")
    public ResponseEntity<List<Account>> getAccountsByType(@PathVariable("typeAccount") Account.TypeAccount typeAccount){
        if (typeAccount != null) {
            return new ResponseEntity<>(accountRepository.findAllByTypeAccount(typeAccount), HttpStatus.OK);
        }
        return ResponseEntity.ok(accountRepository.findAll());
    }

    @GetMapping(value = "/account/number")
    public ResponseEntity<List<Account>> getAccountByNumber(@RequestParam(value = "number", required = false) Long number){
        if (number != null) {
            return new ResponseEntity<>(accountRepository.findAllByNumber(number), HttpStatus.OK);
        }
        return ResponseEntity.ok(accountRepository.findAll());
    }
}