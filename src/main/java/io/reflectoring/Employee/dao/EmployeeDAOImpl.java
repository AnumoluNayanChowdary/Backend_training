package io.reflectoring.Employee.dao;

import io.reflectoring.Employee.models.Employee;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository("employeeDAO")
public class EmployeeDAOImpl implements EmployeeDAO {

    @Autowired
    @Qualifier("employeeSessionFactory")
    private SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public List<Employee> getAllEmployees() {
        return getCurrentSession()
                .createQuery("select e from Employee e", Employee.class)
                .getResultList();
    }

    @Override
    public Employee getEmployee(int id) {
        return getCurrentSession().find(Employee.class, id);
    }

    @Override
    public void saveOrUpdate(Employee employee) {
        Timestamp now = new Timestamp(System.currentTimeMillis());

        if (employee.getId() == 0) {
            employee.setCreatedOn(now);
        }
        employee.setLastModifiedOn(now);

        getCurrentSession().merge(employee);
    }

    @Override
    public void delete(int id) {
        Employee employee = getEmployee(id);
        if (employee != null) {
            getCurrentSession().remove(employee);
        }
    }

    @Override
    public List<Employee> getEmployeesByClientId(int clientId, int limit, int offset) {
        return getCurrentSession()
                .createQuery("FROM Employee e WHERE e.clientId = :clientId", Employee.class)
                .setParameter("clientId", clientId)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }
}
