package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class EmployeeStatusRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeStatusRepository employeeStatusRepository;

    @Test
    void testFindByIdAndIsActive() {
        EmployeeStatus status = new EmployeeStatus();
        status.setEmpStatusName("ACTIVE");
        status.setCreatedDate(LocalDateTime.now());
        status.setCreatedBy(1);
        status.setIsActive(1);
        status = entityManager.persist(status);
        entityManager.flush();

        Optional<EmployeeStatus> found = employeeStatusRepository.findByIdAndIsActive(status.getEmpStatusId(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByStatusNameAndIsActive() {
        EmployeeStatus status = new EmployeeStatus();
        status.setEmpStatusName("ACTIVE");
        status.setCreatedDate(LocalDateTime.now());
        status.setCreatedBy(1);
        status.setIsActive(1);
        entityManager.persist(status);
        entityManager.flush();

        Optional<EmployeeStatus> found = employeeStatusRepository.findByStatusNameAndIsActive("ACTIVE", 1);
        assertThat(found).isPresent();
    }
}
