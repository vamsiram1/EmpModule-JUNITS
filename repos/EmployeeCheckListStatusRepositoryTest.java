package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmployeeCheckListStatus;

@DataJpaTest
@ActiveProfiles("test")
public class EmployeeCheckListStatusRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;

    @Test
    void testFindByCheck_app_status_name() {
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Forward to CO");
        status.setCreated_date(LocalDateTime.now());
        status.setCreated_by(1);
        status.setIs_active(1);
        entityManager.persist(status);
        entityManager.flush();

        Optional<EmployeeCheckListStatus> found = employeeCheckListStatusRepository.findByCheck_app_status_name("Forward to CO");
        assertThat(found).isPresent();
    }

    @Test
    void testFindByCheck_app_status_nameAndIs_active() {
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Forward to CO");
        status.setCreated_date(LocalDateTime.now());
        status.setCreated_by(1);
        status.setIs_active(1);
        entityManager.persist(status);
        entityManager.flush();

        Optional<EmployeeCheckListStatus> found = employeeCheckListStatusRepository.findByCheck_app_status_nameAndIs_active("Forward to CO", 1);
        assertThat(found).isPresent();
        
        found = employeeCheckListStatusRepository.findByCheck_app_status_nameAndIs_active("Forward to CO", 0);
        assertThat(found).isNotPresent();
    }
}
