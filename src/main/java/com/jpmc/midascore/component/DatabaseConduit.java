package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConduit {
    private final UserRepository userRepository;

    public DatabaseConduit(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void save(UserRecord userRecord) {
        UserRecord existingUser = userRepository.findByName(userRecord.getName());
        if (existingUser != null) {
            existingUser.setBalance(userRecord.getBalance());
            userRepository.save(existingUser);
        } else {
            userRepository.save(userRecord);
        }
    }
}
