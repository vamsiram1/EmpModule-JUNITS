package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Department;
import com.employee.entity.EmployeeType;

@DataJpaTest
@ActiveProfiles("test")
public class DepartmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DepartmentRepository departmentRepository;

    private EmployeeType empType;

    @BeforeEach
    void setUp() {
        empType = new EmployeeType();
        empType.setEmp_type("Permanent");
        empType.setIsActive(1);
        empType = entityManager.persist(empType);
    }

    @Test
    void testFindByIsActive() {
        Department dept = new Department();
        dept.setDepartment_name("IT");
        dept.setIsActive(1);
        dept.setEmpTypeId(empType);
        entityManager.persist(dept);
        
        entityManager.flush();

        List<Department> activeDepts = departmentRepository.findByIsActive(1);
        assertThat(activeDepts).hasSize(1);
        assertThat(activeDepts.get(0).getDepartment_name()).isEqualTo("IT");
    }

    @Test
    void testFindByIdAndIsActive() {
        Department dept = new Department();
        dept.setDepartment_name("IT");
        dept.setIsActive(1);
        dept.setEmpTypeId(empType);
        dept = entityManager.persist(dept);
        entityManager.flush();

        Optional<Department> found = departmentRepository.findByIdAndIsActive(dept.getDepartment_id(), 1);
        assertThat(found).isPresent();
        
        found = departmentRepository.findByIdAndIsActive(dept.getDepartment_id(), 0);
        assertThat(found).isNotPresent();
    }

    @Test
    void testFindActiveDepartmentNamesWithTypes() {
        Department dept = new Department();
        dept.setDepartment_name("IT");
        dept.setIsActive(1);
        dept.setEmpTypeId(empType);
        entityManager.persist(dept);
        entityManager.flush();

        List<com.employee.dto.GenericDropdownDTO> results = departmentRepository.findActiveDepartmentNamesWithTypes();
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).contains("IT");
    }

    @Test
    void testFindByDepartmentNameAndIsActive() {
        Department dept = new Department();
        dept.setDepartment_name("IT");
        dept.setIsActive(1);
        dept.setEmpTypeId(empType);
        entityManager.persist(dept);
        entityManager.flush();

        Optional<Department> found = departmentRepository.findByDepartmentNameAndIsActive("IT", 1);
        assertThat(found).isPresent();
    }

    @Test
    void testExistsByDepartmentName() {
        Department dept = new Department();
        dept.setDepartment_name("IT");
        dept.setIsActive(1);
        dept.setEmpTypeId(empType);
        entityManager.persist(dept);
        entityManager.flush();

        boolean exists = departmentRepository.existsByDepartmentName("IT");
        assertThat(exists).isTrue();
        
        exists = departmentRepository.existsByDepartmentName("HR");
        assertThat(exists).isFalse();
    }
}
