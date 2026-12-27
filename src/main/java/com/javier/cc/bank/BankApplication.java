package com.javier.cc.bank;

import com.javier.cc.bank.models.Account;
import com.javier.cc.bank.models.Customer;
import com.javier.cc.bank.repositories.AccountRepository;
import com.javier.cc.bank.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Profile;

import java.util.Arrays;

@Profile("!test") //Run every time EXCEPT Tests
@ComponentScan(value = "com.javier.cc.bank.repositories , com.javier.cc.bank.models, com.javier.cc.bank.controllers") //No leía las clases de estos paquetes.
@SpringBootApplication(scanBasePackages = "com.javier.cc.bank")
public class BankApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankApplication.class, args);

    }
    @Bean
    CommandLineRunner initData(AccountRepository accountRepository, CustomerRepository customerRepository) {
        return args -> {
            System.out.println("=========================================");
            System.out.println(">>> INICIANDO CARGA DE DATOS COMPLETOS...");
            System.out.println("=========================================");

            if (customerRepository.count() == 0) {
                char[] password = {'p', 'a', 's', 's', 'w', 'o', 'r', 'd'};

                // 1. Crear y guardar los clientes usando setters estándar
                Customer customer1 = new Customer();
                customer1.setName("Michael Knight");
                customer1.setAddress("4 Liberton Park");
                customer1.setPassword(Arrays.toString(password));
                customer1.setEmail("michaelknight@gmail.com");
                customerRepository.save(customer1);

                Customer customer2 = new Customer();
                customer2.setName("Willie Sanders");
                customer2.setAddress("25 Rose Crescent");
                customer2.setPassword(Arrays.toString(password));
                customer2.setEmail("williesanders@gmail.com");
                customerRepository.save(customer2);

                Customer customer3 = new Customer();
                customer3.setName("John Smith");
                customer3.setAddress("1 Boulevard");
                customer3.setPassword(Arrays.toString(password));
                customer3.setEmail("johnsmith@gmail.com");
                customerRepository.save(customer3);

                Customer customer4 = new Customer();
                customer4.setName("Richard Mouse");
                customer4.setAddress("7 Lasswade");
                customer4.setPassword(Arrays.toString(password));
                customer4.setEmail("richarmouse@gmail.com");
                customerRepository.save(customer4);

                Customer customer5 = new Customer();
                customer5.setName("David Horse");
                customer5.setAddress("3 Newington Road");
                customer5.setPassword(Arrays.toString(password));
                customer5.setEmail("davidhorse@gmail.com");
                customerRepository.save(customer5);

                // 2. Crear y guardar las cuentas de Ahorros (Savings)
                accountRepository.save(new Account(1234, Account.TypeAccount.SAVINGS, customer1));
                accountRepository.save(new Account(1235, Account.TypeAccount.SAVINGS, customer2));
                accountRepository.save(new Account(1236, Account.TypeAccount.SAVINGS, customer3));
                accountRepository.save(new Account(1237, Account.TypeAccount.SAVINGS, customer4));
                accountRepository.save(new Account(1238, Account.TypeAccount.SAVINGS, customer5));

                // 3. Crear y guardar las cuentas de Mercado (Market)
                accountRepository.save(new Account(2234, Account.TypeAccount.MARKET, customer1));
                accountRepository.save(new Account(2235, Account.TypeAccount.MARKET, customer2));
                accountRepository.save(new Account(2236, Account.TypeAccount.MARKET, customer3));
                accountRepository.save(new Account(2237, Account.TypeAccount.MARKET, customer4));
                accountRepository.save(new Account(2238, Account.TypeAccount.MARKET, customer5));

                // 4. Crear y guardar las cuentas de Broker (Brokerage)
                accountRepository.save(new Account(3234, Account.TypeAccount.BROKERAGE, customer1));
                accountRepository.save(new Account(3235, Account.TypeAccount.BROKERAGE, customer2));
                accountRepository.save(new Account(3236, Account.TypeAccount.BROKERAGE, customer3));
                accountRepository.save(new Account(3237, Account.TypeAccount.BROKERAGE, customer4));
                accountRepository.save(new Account(3238, Account.TypeAccount.BROKERAGE, customer5));

                System.out.println(">>> ¡Todos los clientes y cuentas se han cargado con éxito!");
            } else {
                System.out.println(">>> La base de datos ya contenía registros.");
            }
        };
    }
}
