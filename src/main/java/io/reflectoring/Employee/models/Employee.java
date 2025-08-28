package io.reflectoring.Employee.models;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Data
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "emp_name")
    private String empName;

    private String department;
    private double salary;

    @Column(name = "creator_id")
    private int creatorId;

    @Column(name = "client_id")
    private int clientId;

    private boolean enable;

    @CreationTimestamp
    @Column(name = "created_on", updatable = false, columnDefinition = "TIMESTAMP")
    private Timestamp createdOn;

    @UpdateTimestamp
    @Column(name = "last_modified_on", columnDefinition = "TIMESTAMP")
    private Timestamp lastModifiedOn;
}
