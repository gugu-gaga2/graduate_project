package com.example.smcom;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
public class TestPasswordEncoder {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void testPasswordEncoder() {
        String password = "123456";
        String encodedPassword = passwordEncoder.encode(password);
        System.out.println("加密后的密码: " + encodedPassword);
        boolean matches = passwordEncoder.matches(password, encodedPassword);
        System.out.println("密码匹配: " + matches);
    }
}
