package com.javier.cc.bank.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@Entity
@Table(name = "accounts")
public class Account {

    public enum TypeAccount {
        SAVINGS, MARKET, BROKERAGE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "number", nullable = false, unique = true)
    private long number;

    @Column(name = "type", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private TypeAccount typeAccount;

    @ManyToOne
    @JsonIgnoreProperties({"accounts"})
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    public Account(long number, TypeAccount type, Customer customer) {
        this.number = number;
        this.typeAccount = type; // Antes asignaba a una variable local
        this.customer = customer;
    }

    public Account(TypeAccount type) {
        this.typeAccount = type;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setNumber(long number) {
        this.number = number;
    }

    public void setType(TypeAccount type) {
        this.typeAccount = type; // Antes asignaba a una variable local
    }

    // Getter estándar (además @Getter ya genera getTypeAccount())
    public TypeAccount getType() {
        return this.typeAccount;
    }
}