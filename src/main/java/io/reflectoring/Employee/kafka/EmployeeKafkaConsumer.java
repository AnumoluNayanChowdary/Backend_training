package io.reflectoring.Employee.kafka;

import io.reflectoring.Employee.cache.EmployeeCache;
import io.reflectoring.Employee.models.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EmployeeKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmployeeKafkaConsumer.class);

    @Autowired
    private EmployeeCache employeeCache;

    @KafkaListener(topics = "employee-events", groupId = "employee-group")
    public void listen(Employee employee) {
        if (employee != null) {
            employeeCache.setEmployee(employee);
            log.info("Updated Redis cache from Kafka for Employee ID: {}", employee.getId());
        } else {
            log.warn("Received null employee object from Kafka");
        }
    }
}
