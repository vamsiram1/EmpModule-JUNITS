package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmployeeType;

@DataJpaTest
@ActiveProfiles("test")
public class EmployeeTypeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeTypeRepository employeeTypeRepository;

    @Test
    void testFindByIdAndIsActive() {
        EmployeeType type = new EmployeeType();
        type.setEmp_type("Permanent");
        type.setIsActive(1);
        type = entityManager.persist(type);
        entityManager.flush();

        Optional<EmployeeType> found = employeeTypeRepository.findByIdAndIsActive(type.getEmp_type_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByIsActive() {
        EmployeeType type = new EmployeeType();
        type.setEmp_type("Permanent");
        type.setIsActive(1);
        entityManager.persist(type);
        entityManager.flush();

        List<EmployeeType> results = employeeTypeRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
