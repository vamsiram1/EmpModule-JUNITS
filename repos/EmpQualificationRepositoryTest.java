package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.dto.EmpQualificationDTO;
import com.employee.entity.EmpQualification;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;
import com.employee.entity.Qualification;
import com.employee.entity.QualificationDegree;

@DataJpaTest
@ActiveProfiles("test")
public class EmpQualificationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpQualificationRepository empQualificationRepository;

    private Employee employee;
    private Qualification qualification;
    private QualificationDegree degree;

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

        qualification = new Qualification();
        qualification.setQualification_name("Post Graduation");
        qualification.setIsActive(1);
        qualification = entityManager.persist(qualification);

        degree = new QualificationDegree();
        degree.setDegree_name("M.Tech");
        degree.setQualification_id(qualification);
        degree.setIs_active(1);
        degree = entityManager.persist(degree);

        EmpQualification eq = new EmpQualification();
        eq.setEmp_id(employee);
        eq.setQualification_id(qualification);
        eq.setQualification_degree_id(degree);
        eq.setInstitute("IIT");
        eq.setUniversity("IIT University");
        eq.setPassedout_year(2015);
        eq.setIs_active(1);
        eq.setCreated_date(LocalDateTime.now());
        entityManager.persist(eq);
        
        entityManager.flush();
    }

    @Test
    void testFindQualificationsByPayrollId() {
        List<EmpQualificationDTO> results = empQualificationRepository.findQualificationsByPayrollId("TEMP001");
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getQualification()).isEqualTo("Post Graduation");
    }

    @Test
    void testFindByEmployeeAndActiveStatus() {
        List<EmpQualification> results = empQualificationRepository.findByEmployeeAndActiveStatus(employee, 1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindActiveQualificationsByEmployee() {
        List<EmpQualification> results = empQualificationRepository.findActiveQualificationsByEmployee(Optional.of(employee));
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmp_id_PayRollIdAndIsActive() {
        List<EmpQualification> results = empQualificationRepository.findByEmp_id_PayRollIdAndIsActive("PERM001", 1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindQualificationsByTempPayrollId() {
        List<EmpQualification> results = empQualificationRepository.findQualificationsByTempPayrollId("TEMP001");
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmp_id_TempPayrollIdAndIsActive() {
        List<EmpQualification> results = empQualificationRepository.findByEmp_id_TempPayrollIdAndIsActive("TEMP001", 1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmpIdAndIsActive() {
        List<EmpQualification> results = empQualificationRepository.findByEmpIdAndIsActive(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindEmployeesByInstituteAndQualification() {
        // Create another employee with same institute and qualification
        Employee employee2 = new Employee();
        employee2.setFirst_name("Jane");
        employee2.setLast_name("Doe");
        employee2.setIs_active(1);
        employee2.setEmp_check_list_status_id(employee.getEmp_check_list_status_id());
        employee2.setEmp_status_id(employee.getEmp_status_id());
        employee2.setCreated_by(1);
        employee2.setCreated_date(LocalDateTime.now());
        employee2.setPrimary_mobile_no(9876543210L);
        employee2.setSsc_no(12345678L);
        employee2 = entityManager.persist(employee2);

        EmpQualification eq2 = new EmpQualification();
        eq2.setEmp_id(employee2);
        eq2.setQualification_id(qualification);
        eq2.setQualification_degree_id(degree);
        eq2.setInstitute("IIT");
        eq2.setIs_active(1);
        eq2.setCreated_date(LocalDateTime.now());
        entityManager.persist(eq2);
        entityManager.flush();

        List<Employee> employees = empQualificationRepository.findEmployeesByInstituteAndQualification("IIT", qualification.getQualification_id(), employee.getEmp_id());
        assertThat(employees).hasSize(1);
        assertThat(employees.get(0).getFirst_name()).isEqualTo("Jane");
    }
}
