package com.jpmc.midascore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.repository.UserRepository;

@RestController
public class BalanceController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/balance")
    public Balance getBalance(@RequestParam String userId) {
        try {
            // Find user by ID, return 0 if not found
            UserRecord user = userRepository.findById(Long.parseLong(userId));
            
            if (user == null) {
                return new Balance(0.0f);
            }
            
            return new Balance((float) user.getBalance());
        } catch (NumberFormatException e) {
            // If userId is not a valid number, return balance of 0
            return new Balance(0.0f);
        }
    }
}