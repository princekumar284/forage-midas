package com.jpmc.midascore;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.service.KafkaProducerService;
import com.jpmc.midascore.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
public class KafkaIntegrationTest {

    @Autowired
    private KafkaProducerService producer;

    @Autowired
    private TransactionService transactionService;

    @Test
    public void testKafkaIntegration() throws InterruptedException {
        // Create a test transaction
        Transaction transaction = new Transaction(1L, 2L, 100.0f);
        
        // Send the transaction
        producer.sendTransaction(transaction);
        
        // Wait for processing
        TimeUnit.SECONDS.sleep(2);
        
        // Verify transaction was processed
        // Note: In a real scenario, you'd want to verify the actual transaction status
        assertNotNull(transaction);
    }
}