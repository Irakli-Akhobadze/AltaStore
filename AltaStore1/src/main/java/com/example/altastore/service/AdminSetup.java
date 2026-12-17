package com.example.altastore.service;

import com.example.altastore.entity.AdminAccount;
import com.example.altastore.repository.AdminAccountRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminSetup implements CommandLineRunner {
    private final AdminAccountRepository admins;

    public AdminSetup(AdminAccountRepository admins) {
        this.admins = admins;
    }

    @Override
    public void run(String... args) {
        String password = "Admin12345!";
        if (password != null && !password.isBlank() && !admins.existsById("admin")) {
            AdminAccount admin = new AdminAccount();
            admin.setUsername("admin");
            admin.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
            admins.save(admin);
        }
    }
}
