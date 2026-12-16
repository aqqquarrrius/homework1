package org.example.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {
    @Getter
    @EqualsAndHashCode.Include
    private String id;

    @Getter
    private String name;

    @ToString.Exclude
    private List<BankAccount> accounts = new ArrayList<>();

    @Getter
    @ToString.Exclude
    private String phone;

    @Getter
    @ToString.Exclude
    private String email;

    public User(String id, String name) {
        this(id, name, null, null);
    }

    public User(String id, String name, String phone, String email) {
        if(id == null || id.isBlank()){
            throw new IllegalArgumentException("ID не может быть пустым");
        }
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public List<BankAccount> getAccounts(){
        return List.copyOf(accounts);
    }

    public void addAccount(BankAccount account) {
        if(account != null && !accounts.contains(account)){
            accounts.add(account);
        }
    }
}