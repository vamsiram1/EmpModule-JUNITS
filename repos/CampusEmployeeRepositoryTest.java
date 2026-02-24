package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Campus;
import com.employee.entity.CampusEmployee;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class CampusEmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CampusEmployeeRepository campusEmployeeRepository;

    private Campus campus;
    private Employee employee;

    @BeforeEach
    void setUp() {
        campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Test Campus");
        campus.setIsActive(1);
        campus = entityManager.persist(campus);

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
        employee = entityManager.persist(employee);

        CampusEmployee campusEmployee = new CampusEmployee();
        campusEmployee.setCmpsId(campus);
        campusEmployee.setEmpId(employee);
        campusEmployee.setIsActive(1);
        campusEmployee.setCreatedBy(1);
        campusEmployee.setCreatedDate(LocalDateTime.now());
        entityManager.persist(campusEmployee);
        
        entityManager.flush();
    }

    @Test
    void testFindByEmpId() {
        List<CampusEmployee> results = campusEmployeeRepository.findByEmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getEmpId().getEmp_id()).isEqualTo(employee.getEmp_id());
    }

    @Test
    void testFindByEmpIdAndCmpsId() {
        List<CampusEmployee> results = campusEmployeeRepository.findByEmpIdAndCmpsId(employee.getEmp_id(), campus.getCampusId());
        assertThat(results).isNotEmpty();
    }
}
