package io.reflectoring.Employee.cache;

import io.reflectoring.Employee.models.Employee;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
public class EmployeeCache {

    @Autowired
    private RedissonClient redissonClient;

    private static final String EMPLOYEE_KEY_PREFIX = "employee:";

    public Employee findEmployeeById(int employeeId) {
        RBucket<Employee> bucket = redissonClient.getBucket(EMPLOYEE_KEY_PREFIX + employeeId);
        return bucket.get();
    }

    public void setEmployee(Employee employee) {
        RBucket<Employee> bucket = redissonClient.getBucket(EMPLOYEE_KEY_PREFIX + employee.getId());
        bucket.set(employee, 1, TimeUnit.HOURS);  // cache for 1 hour
    }

    public void updateEmployeeCache(Employee employee) {
        // Essentially same as setEmployee, but for semantic clarity
        RBucket<Employee> bucket = redissonClient.getBucket(EMPLOYEE_KEY_PREFIX + employee.getId());
        bucket.set(employee, 1, TimeUnit.HOURS);  // overwrite existing cache
    }

    public void evictEmployeeCache(int employeeId) {
        RBucket<Employee> bucket = redissonClient.getBucket(EMPLOYEE_KEY_PREFIX + employeeId);
        bucket.delete();
    }
}
