package com.example.altastore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "admin_accounts")
@Getter
@Setter
public class AdminAccount {
    @Id
    private String username;

    @Column(nullable = false)
    private String passwordHash;
}
