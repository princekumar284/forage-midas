package com.jpmc.midascore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
public class WilburBalanceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private UserPopulator userPopulator;

    @Autowired
    private FileLoader fileLoader;

    @Test
    public void findWilburBalance() throws InterruptedException {
        // Follow exact same pattern as TaskFourTests
        System.out.println("Starting Task 4 test...");
        userPopulator.populate();
        String[] transactionLines = fileLoader.loadStrings("/test_data/alskdjfh.fhdjsk");
        
        System.out.println("Processing " + transactionLines.length + " transactions...");
        
        for (String transactionLine : transactionLines) {
            System.out.println("Sending transaction: " + transactionLine);
            kafkaProducer.send(transactionLine);
        }
        
        // Wait for all transactions to be processed
        System.out.println("Waiting for transactions to be processed...");
        Thread.sleep(8000);
        
        // Find all users and their balances
        System.out.println("===========================================");
        System.out.println("ALL USER BALANCES AFTER TASK 4:");
        Iterable<UserRecord> allUsers = userRepository.findAll();
        for (UserRecord user : allUsers) {
            System.out.println("User: " + user.getName() + ", Balance: " + user.getBalance());
            if ("wilbur".equals(user.getName())) {
                System.out.println("*** WILBUR'S FINAL BALANCE: " + user.getBalance() + " ***");
            }
        }
        System.out.println("===========================================");
    }
}
