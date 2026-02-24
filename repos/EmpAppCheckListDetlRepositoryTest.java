package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpAppCheckListDetl;
import com.employee.entity.EmployeeCheckListStatus;

@DataJpaTest
@ActiveProfiles("test")
public class EmpAppCheckListDetlRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpAppCheckListDetlRepository empAppCheckListDetlRepository;

    @Test
    void testFindByIdAndIsActiveNative() {
        EmpAppCheckListDetl detl = new EmpAppCheckListDetl();
        detl.setCheckListDetlName("Personal Info");
        detl.setIsActive(1);
        detl.setCreatedDate(LocalDateTime.now());
        detl.setCreatedBy(1);
        detl = entityManager.persist(detl);
        entityManager.flush();

        Optional<Object[]> found = empAppCheckListDetlRepository.findByIdAndIsActiveNative(detl.getEmpAppCheckListDetlId(), 1);
        assertThat(found).isPresent();
        // The native query result is wrapped: found.get() is an Object[] of rows,
        // so found.get()[0] is the first row (an Object[] of column values).
        Object[] rowData = (Object[]) found.get()[0];
        assertThat(rowData[1]).isEqualTo("Personal Info");
    }

    @Test
    void testExistsByIdAndIsActive() {
        EmpAppCheckListDetl detl = new EmpAppCheckListDetl();
        detl.setIsActive(1);
        detl.setCreatedDate(LocalDateTime.now());
        detl.setCreatedBy(1);
        detl = entityManager.persist(detl);
        entityManager.flush();

        boolean exists = empAppCheckListDetlRepository.existsByIdAndIsActive(detl.getEmpAppCheckListDetlId(), 1);
        assertThat(exists).isTrue();
    }

    @Test
    void testFindByIsActiveNative() {
        EmpAppCheckListDetl detl = new EmpAppCheckListDetl();
        detl.setIsActive(1);
        detl.setCreatedDate(LocalDateTime.now());
        detl.setCreatedBy(1);
        entityManager.persist(detl);
        entityManager.flush();

        List<Object[]> results = empAppCheckListDetlRepository.findByIsActiveNative(1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByCheck_app_status_name() {
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Forward to CO");
        status.setCreated_date(LocalDateTime.now());
        status.setCreated_by(1);
        status.setIs_active(1);
        entityManager.persist(status);
        entityManager.flush();

        Optional<EmployeeCheckListStatus> found = empAppCheckListDetlRepository.findByCheck_app_status_name("Forward to CO");
        assertThat(found).isPresent();
    }
}
