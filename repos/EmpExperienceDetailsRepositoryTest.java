package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class EmpExperienceDetailsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpExperienceDetailsRepository empExperienceDetailsRepository;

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
        employee.setEmail("john.doe@example.com");
        employee.setPrimary_mobile_no(1234567890L);
        employee.setIs_active(1);
        employee.setEmp_check_list_status_id(checkListStatus);
        employee.setEmp_status_id(status);
        employee.setCreated_by(1);
        employee.setCreated_date(LocalDateTime.now());
        employee.setTempPayrollId("TEMP001");
        employee.setPayRollId("PERM001");
        employee = entityManager.persist(employee);

        EmpExperienceDetails exp = new EmpExperienceDetails();
        exp.setEmployee_id(employee);
        exp.setPre_organigation_name("Prev Org");
        exp.setDate_of_join(Date.valueOf("2020-01-01"));
        exp.setDate_of_leave(Date.valueOf("2022-01-01"));
        exp.setDesignation("Developer");
        exp.setLeaving_reason("Better opportunity");
        exp.setNature_of_duties("Coding");
        exp.setCompany_addr("Hyderabad");
        exp.setGross_salary(50000);
        exp.setIs_active(1);
        exp.setCreated_date(LocalDateTime.now());
        entityManager.persist(exp);
        
        entityManager.flush();
    }

    @Test
    void testFindExperienceByTempPayrollId() {
        List<EmpExperienceDetails> results = empExperienceDetailsRepository.findExperienceByTempPayrollId("TEMP001");
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getPre_organigation_name()).isEqualTo("Prev Org");
    }

    @Test
    void testFindActiveByEmployeeId() {
        List<EmpExperienceDetails> results = empExperienceDetailsRepository.findActiveByEmployeeId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindExperienceByPayrollId() {
        List<EmpExperienceDetails> results = empExperienceDetailsRepository.findExperienceByPayrollId("PERM001");
        assertThat(results).isNotEmpty();
    }
}
