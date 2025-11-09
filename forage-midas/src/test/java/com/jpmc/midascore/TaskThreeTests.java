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
public class TaskThreeTests {
    static final Logger logger = LoggerFactory.getLogger(TaskThreeTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private UserPopulator userPopulator;

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private UserRepository userRepository;

    @Test
    void task_three_verifier() throws InterruptedException {
        userPopulator.populate();
        
        // Log initial waldorf balance
        UserRecord initialWaldorf = userRepository.findByName("waldorf");
        logger.info("INITIAL WALDORF BALANCE: ${}", initialWaldorf.getBalance());
        
        String[] transactionLines = fileLoader.loadStrings("/test_data/mnbvcxz.vbnm");
        logger.info("Processing {} transactions", transactionLines.length);
        
        for (int i = 0; i < transactionLines.length; i++) {
            String transactionLine = transactionLines[i];
            logger.info("Transaction {}: {}", i + 1, transactionLine);
            kafkaProducer.send(transactionLine);
            Thread.sleep(50); // Small delay between transactions
        }
        
        Thread.sleep(3000); // Wait longer for processing

        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        logger.info("Finding waldorf's balance after all transactions are processed");
        
        // Find waldorf user and display balance
        UserRecord waldorf = userRepository.findByName("waldorf");
        if (waldorf != null) {
            logger.info("WALDORF'S BALANCE: ${}", waldorf.getBalance());
            logger.info("WALDORF'S BALANCE (rounded down): {}", (int) Math.floor(waldorf.getBalance()));
        } else {
            logger.error("Waldorf user not found!");
        }
        
        // Display all user balances for reference
        logger.info("----------------------------------------------------------");
        logger.info("Final balances for all users:");
        userRepository.findAll().forEach(user -> {
            logger.info("User {}: ${}", user.getName(), user.getBalance());
        });
        logger.info("----------------------------------------------------------");
        
        logger.info("Test completed - waldorf's balance found!");
    }
}
