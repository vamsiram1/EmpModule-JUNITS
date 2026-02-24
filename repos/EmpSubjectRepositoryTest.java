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

import com.employee.dto.CategoryInfoDTO1;
import com.employee.entity.Department;
import com.employee.entity.Designation;
import com.employee.entity.EmpSubject;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;
import com.employee.entity.EmployeeType;
import com.employee.entity.Orientation;
import com.employee.entity.Subject;

@DataJpaTest
@ActiveProfiles("test")
public class EmpSubjectRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpSubjectRepository empSubjectRepository;

    private Employee employee;
    private Subject subject;
    private Orientation orientation;
    private EmployeeType empType;
    private Department department;
    private Designation designation;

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

        empType = new EmployeeType();
        empType.setEmp_type("Permanent");
        empType.setIsActive(1);
        empType = entityManager.persist(empType);

        department = new Department();
        department.setDepartment_name("IT");
        department.setIsActive(1);
        department.setEmpTypeId(empType);
        department = entityManager.persist(department);

        designation = new Designation();
        designation.setDesignation_name("Lecturer");
        designation.setDepartment(department);
        designation.setIsActive(1);
        designation = entityManager.persist(designation);

        employee = new Employee();
        employee.setFirst_name("John");
        employee.setLast_name("Doe");
        employee.setIs_active(1);
        employee.setEmp_check_list_status_id(checkListStatus);
        employee.setEmp_status_id(status);
        employee.setEmployee_type_id(empType);
        employee.setDepartment(department);
        employee.setDesignation(designation);
        employee.setCreated_by(1);
        employee.setCreated_date(LocalDateTime.now());
        employee.setTempPayrollId("TEMP001");
        employee = entityManager.persist(employee);

        subject = new Subject();
        subject.setSubject_name("Maths");
        subject.setIsActive(1);
        subject = entityManager.persist(subject);

        orientation = new Orientation();
        orientation.setOrientationName("Standard");
        orientation.setIsActive(1);
        orientation = entityManager.persist(orientation);

        EmpSubject es = new EmpSubject();
        es.setEmp_id(employee);
        es.setSubject_id(subject);
        es.setOrientation_id(orientation);
        es.setAgree_no_period(24);
        es.setIs_active(1);
        es.setCreated_date(LocalDateTime.now());
        es.setCreated_by(1);
        entityManager.persist(es);
        
        entityManager.flush();
    }

    @Test
    void testFindCategoryInfoByPayrollId() {
        List<CategoryInfoDTO1> results = empSubjectRepository.findCategoryInfoByPayrollId("TEMP001");
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getSubject()).isEqualTo("Maths");
    }

    @Test
    void testFindActiveSubjectsByEmpId() {
        List<EmpSubject> results = empSubjectRepository.findActiveSubjectsByEmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmp_idInWithSubjectName() {
        List<EmpSubject> results = empSubjectRepository.findByEmp_idInWithSubjectName(List.of(employee));
        assertThat(results).isNotEmpty();
    }
}
