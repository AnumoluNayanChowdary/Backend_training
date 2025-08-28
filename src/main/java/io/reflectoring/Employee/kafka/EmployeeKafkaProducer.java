package io.reflectoring.Employee.kafka;

import io.reflectoring.Employee.models.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class EmployeeKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(EmployeeKafkaProducer.class);
    private static final String TOPIC = "employee-events";

    @Autowired
    private KafkaTemplate<String, Employee> kafkaTemplate;

    public void sendMessage(Employee employee) {
        kafkaTemplate.send(TOPIC, employee);
        log.info("Sent Employee to Kafka topic '{}': {}", TOPIC, employee);
    }
}
