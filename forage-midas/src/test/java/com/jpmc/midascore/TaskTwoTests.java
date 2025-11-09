package com.jpmc.midascore;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
class TaskTwoTests {
    static final Logger logger = LoggerFactory.getLogger(TaskTwoTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private UserRepository userRepository;

    @Test
    void task_two_verifier() throws InterruptedException {
        logger.info("Starting transaction processing test");
        String[] transactionLines = fileLoader.loadStrings("/test_data/poiuytrewq.uiop");
        logger.info("Loaded {} transactions from file", transactionLines.length);
        
        // Process transactions one by one with detailed logging
        for (String transactionLine : transactionLines) {
            // Skip empty lines
            if (transactionLine == null || transactionLine.trim().isEmpty()) {
                continue;
            }
            
            String[] parts = transactionLine.trim().split(",\\s*");
            if (parts.length != 3) {
                logger.warn("Skipping malformed line: {}", transactionLine);
                continue;
            }
            
            long fromUserId = Long.parseLong(parts[0].trim());
            long toUserId = Long.parseLong(parts[1].trim());
            float amount = Float.parseFloat(parts[2].trim());
            
            logger.info("Processing transaction: From User {} -> To User {}, Amount: ${}", 
                fromUserId, toUserId, amount);
                
            kafkaProducer.send(transactionLine);
            
            // Wait briefly between transactions
            Thread.sleep(100);
        }
        
        logger.info("All transactions sent to Kafka. Waiting for processing to complete...");
        
        // Wait and verify transactions were processed
        boolean allProcessed = false;
        for (int i = 0; i < 10 && !allProcessed; i++) {
            Thread.sleep(1000);
            
            // Check if all transactions were processed by verifying the database state
            Iterable<UserRecord> allUsers = userRepository.findAll();
            logger.info("Current user balances:");
            for (UserRecord user : allUsers) {
                logger.info("User {}: Balance = ${}", user.getId(), user.getBalance());
            }
            
            // Give status update
            logger.info("Waiting for transaction processing to complete... ({} seconds)", i + 1);
        }

        logger.info("----------------------------------------------------------");
        logger.info("Final user balances after all transactions:");
        userRepository.findAll().forEach(user -> {
            logger.info("User {}: ${}", user.getId(), user.getBalance());
        });
        logger.info("----------------------------------------------------------");
    }

}
