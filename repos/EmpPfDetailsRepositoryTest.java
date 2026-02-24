package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpPfDetails;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class EmpPfDetailsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpPfDetailsRepository empPfDetailsRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {
        EmployeeCheckListStatus checkListStatus = new EmployeeCheckListStatus();
        checkListStatus.setCheck_app_status_name("SUBMITTED");
        checkListStatus.setCreated_by(1);
        checkListStatus.setCreated_date(LocalDateTime.now());
        checkListStatus.setIs_active(1);
        entityManager.persist(checkListStatus);

        EmployeeStatus status = new EmployeeStatus();
        status.setEmpStatusName("ACTIVE");
        status.setCreatedBy(1);
        status.setCreatedDate(LocalDateTime.now());
        status.setIsActive(1);
        entityManager.persist(status);

        employee = new Employee();
        employee.setFirst_name("John");
        employee.setLast_name("Doe");
        employee.setIs_active(1);
        employee.setEmp_check_list_status_id(checkListStatus);
        employee.setEmp_status_id(status);
        employee.setCreated_by(1);
        employee.setCreated_date(LocalDateTime.now());
        employee = entityManager.persist(employee);

        EmpPfDetails pf = new EmpPfDetails();
        pf.setEmployee_id(employee);
        pf.setPf_no("PF123");
        pf.setUan_no(100200300400L);
        pf.setEsi_no(9988776655L);
        pf.setIs_active(1);
        pf.setCreated_date(LocalDateTime.now());
        entityManager.persist(pf);
        
        entityManager.flush();
    }

    @Test
    void testFindByEmployeeId() {
        Optional<EmpPfDetails> found = empPfDetailsRepository.findByEmployeeId(employee.getEmp_id());
        assertThat(found).isPresent();
    }

    @Test
    void testFindByEmployeeIdAndIsActive() {
        Optional<EmpPfDetails> found = empPfDetailsRepository.findByEmployeeIdAndIsActive(employee.getEmp_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testExistsByEsi_no() {
        boolean exists = empPfDetailsRepository.existsByEsi_no(9988776655L);
        assertThat(exists).isTrue();
    }

    @Test
    void testExistsByUan_no() {
        boolean exists = empPfDetailsRepository.existsByUan_no(100200300400L);
        assertThat(exists).isTrue();
    }
}
