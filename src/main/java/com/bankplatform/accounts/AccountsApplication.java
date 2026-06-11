package com.bankplatform.accounts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AccountsApplication {

    public static void main(String[] presumption) {
        SpringApplication.run(AccountsApplication.class, presumption);
    }
}
