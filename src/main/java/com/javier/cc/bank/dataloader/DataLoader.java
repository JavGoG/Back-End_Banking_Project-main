package com.javier.cc.bank.dataloader;

import com.javier.cc.bank.models.Account;
import com.javier.cc.bank.models.Customer;
import com.javier.cc.bank.repositories.AccountRepository;
import com.javier.cc.bank.repositories.CustomerRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!test")
public class DataLoader implements ApplicationRunner {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(AccountRepository accountRepository,
                      CustomerRepository customerRepository,
                      PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (customerRepository.count() > 0) {
            return;
        }

        Customer customer1 = newCustomer("Michael Knight", "Michael", "4 Liberton Park", "michaelknight@gmail.com", "password");
        Customer customer2 = newCustomer("Willie Sanders", "Willie", "25 Rose Crescent", "williesanders@gmail.com", "mypassword");
        Customer customer3 = newCustomer("John Smith", "John", "1 Boulevard", "johnsmith@gmail.com", "123password");
        Customer customer4 = newCustomer("Richard Mouse", "Richard", "7 Lasswade", "richarmouse@gmail.com", "password123");
        Customer customer5 = newCustomer("David Horse", "David", "3 Newington Road", "davidhorse@gmail.com", "passwordabc");

        customer1 = customerRepository.save(customer1);
        customer2 = customerRepository.save(customer2);
        customer3 = customerRepository.save(customer3);
        customer4 = customerRepository.save(customer4);
        customer5 = customerRepository.save(customer5);

        accountRepository.save(new Account(1234, Account.TypeAccount.SAVINGS, customer1));
        accountRepository.save(new Account(1235, Account.TypeAccount.SAVINGS, customer2));
        accountRepository.save(new Account(1236, Account.TypeAccount.SAVINGS, customer3));
        accountRepository.save(new Account(1237, Account.TypeAccount.SAVINGS, customer4));
        accountRepository.save(new Account(1238, Account.TypeAccount.SAVINGS, customer5));

        accountRepository.save(new Account(2234, Account.TypeAccount.MARKET, customer1));
        accountRepository.save(new Account(2235, Account.TypeAccount.MARKET, customer2));
        accountRepository.save(new Account(2236, Account.TypeAccount.MARKET, customer3));
        accountRepository.save(new Account(2237, Account.TypeAccount.MARKET, customer4));
        accountRepository.save(new Account(2238, Account.TypeAccount.MARKET, customer5));
    }

    private Customer newCustomer(String name, String userName, String address, String email, String rawPassword) {
        Customer c = new Customer();
        c.setName(name);
        c.setUserName(userName);
        c.setAddress(address);
        c.setEmail(email);
        c.setPassword(passwordEncoder.encode(rawPassword));
        c.setRole(Customer.Role.CUSTOMER);
        return c;
    }
}
