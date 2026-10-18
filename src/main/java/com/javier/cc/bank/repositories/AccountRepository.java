package com.javier.cc.bank.repositories;

import com.javier.cc.bank.models.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByNumber(Long number);
    List<Account> findByCustomerId(Long customerId);
    List<Account> findAll();
    Optional<Account> findById(Long id);
    void deleteById(Long id);
    Account save(Account account);
    // Método para buscar cuentas por tipo
    List<Account> findAllByTypeAccount(Account.TypeAccount typeAccount);

    // Método para buscar cuentas por número
    List<Account> findAllByNumber(Long number);
    // Añade esta línea para que Spring reconozca el método por el ID del cliente:
    List<Account> findAllByCustomerId(Long customerId);
}
