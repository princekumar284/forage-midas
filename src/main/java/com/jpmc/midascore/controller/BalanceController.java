package com.jpmc.midascore.controller;

import com.jpmc.midascore.dto.ApiResponse;
import com.jpmc.midascore.dto.BalanceDTO;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/balance")
public class BalanceController {
    private final UserRepository userRepository;

    public BalanceController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<BalanceDTO>> getBalance(@PathVariable Long userId) {
        UserRecord user = userRepository.findById(userId.longValue());
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        BalanceDTO balanceDTO = new BalanceDTO(user.getId(), user.getName(), user.getBalance());
        return ResponseEntity.ok(new ApiResponse<>("success", "Balance retrieved successfully", balanceDTO));
    }
}