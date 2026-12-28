package com.javier.cc.bank.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter // Genera getters con Lombok para los campos de la entidad
@Setter
@AllArgsConstructor
@Entity // Marca la clase como entidad JPA mapeada a base de datos
@NoArgsConstructor // Constructor vacío requerido por JPA/Hibernate
@Table(name = "customers") // Nombre de la tabla en PostgreSQL (coincide con Flyway V1)
public class Customer {

    // Roles permitidos para el control de acceso en Spring Security
    public enum Role {
        CUSTOMER,
        ADMIN
    }

    @Id // Clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Autoincremental en PostgreSQL (BIGSERIAL)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "address", length = 255)
    private String address;

    // Nombre en snake_case para coincidir con V1__init_schema.sql y pasar ddl-auto=validate
    @Column(name = "user_name", nullable = false, unique = true, length = 80)
    private String userName;

    // WRITE_ONLY permite recibir la contraseña en entrada (p. ej. registro), pero nunca devolverla en JSON
    // Se almacena como String para guardar el hash (p. ej. BCrypt) generado en el servicio
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    // Se guarda como texto ('CUSTOMER' / 'ADMIN') para legibilidad y restricciones CHECK en BD
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Role role = Role.CUSTOMER;

    // Relación 1:N con Account; JsonIgnoreProperties evita bucles infinitos al serializar JSON
    @JsonIgnoreProperties({"customer"})
    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Account> accounts = new ArrayList<>();

    // Constructor de conveniencia: asigna CUSTOMER por defecto si no se especifica rol
    public Customer(Long id, String name, String address, String password, String email, String userName) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.accounts = new ArrayList<>();
        this.password = password;
        this.email = email;
        this.userName = userName;
        this.role = Role.CUSTOMER;
    }

    // Constructor completo con rol explícito (con respaldo seguro a CUSTOMER)
    public Customer(Long id, String name, String address, String password, String email, String userName, Role role) {
        this(id, name, address, password, email, userName);
        this.role = role != null ? role : Role.CUSTOMER;
    }

    // Se excluye password a propósito para no filtrar credenciales en logs
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                '}';
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}