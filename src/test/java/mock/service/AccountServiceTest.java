package mock.service;

import com.javier.cc.bank.models.Account;
import com.javier.cc.bank.models.Customer;
import com.javier.cc.bank.repositories.AccountRepository;
import com.javier.cc.bank.service.AccountService;
import mock.dataLoader.DataMockLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository; // Mockeamos la interfaz JPA

    @InjectMocks
    private AccountService accountService; // Servicio a testear

    @Test
    void TestFindAll(){
        //Given
        DataMockLoader dataMockLoader = new DataMockLoader();
        dataMockLoader.cargarDatos();
        //When
        when(accountRepository.findAll()).thenReturn(DataMockLoader.getAccounts());
        List<Account> result = accountService.findAll();
        //Then
        System.out.println(result);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1234, result.get(0).getNumber());
        assertEquals("Michael Knight", result.get(0).getCustomer().getName());
        verify(accountRepository).findAll();
    }

    @Test
    void testFindById(){
        //Given
        Long id = 1L;
        //When
        when(accountRepository.findById(anyLong())).thenReturn(Optional.of(DataMockLoader.cargarAccount()));
        Optional<Account> account = accountService.findById(id);
        //Then
        System.out.println(account);
        assertNotNull(account);
        assertFalse(account.isEmpty());
        assertEquals(1235, account.get().getNumber());
        assertEquals("Willie Sanders", account.get().getCustomer().getName());
        verify(accountRepository).findById(anyLong());
    }

    @Test
    void testDeleteById(){
        //Given
        Long id = 1L;
        //When
        accountService.deleteById(id); // Probamos el método del servicio
        //Then
        ArgumentCaptor<Long> longArgumentCaptor = ArgumentCaptor.forClass(Long.class);
        verify(accountRepository).deleteById(longArgumentCaptor.capture());
        assertEquals(1L, longArgumentCaptor.getValue());
    }

    @Test
    void testSave(){
        //Given
        char[] password3 = {'1', '2', '3', 'p', 'a', 's', 's', 'w', 'o', 'r', 'd'};
        Customer customer3 = new Customer(3L, "John Smith", "1 Boulevard", password3, "johnsmith@gmail.com", "John");
        Account account = new Account(2236, Account.TypeAccount.MARKET, customer3);
        //When
        accountService.save(account); // Probamos el método del servicio
        //Then
        ArgumentCaptor<Account> accountArgumentCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(accountArgumentCaptor.capture());
        assertEquals(2236, accountArgumentCaptor.getValue().getNumber());
        assertEquals("John Smith", accountArgumentCaptor.getValue().getCustomer().getName());
    }
}