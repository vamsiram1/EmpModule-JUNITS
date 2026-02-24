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
import com.employee.entity.Designation;
import com.employee.entity.EmployeeType;

@DataJpaTest
@ActiveProfiles("test")
public class DesignationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DesignationRepository designationRepository;

    private Department department;
    private EmployeeType empType;

    @BeforeEach
    void setUp() {
        empType = new EmployeeType();
        empType.setEmp_type("Permanent");
        empType.setIsActive(1);
        empType = entityManager.persist(empType);

        department = new Department();
        department.setDepartment_name("IT");
        department.setIsActive(1);
        department.setEmpTypeId(empType);
        department = entityManager.persist(department);
    }

    @Test
    void testFindByIdAndIsActive() {
        Designation designation = new Designation();
        designation.setDesignation_name("Software Engineer");
        designation.setDepartment(department);
        designation.setIsActive(1);
        designation = entityManager.persist(designation);
        entityManager.flush();

        Optional<Designation> found = designationRepository.findByIdAndIsActive(designation.getDesignation_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByDepartmentId_DepartmentIdAndIsActive() {
        Designation designation = new Designation();
        designation.setDesignation_name("Software Engineer");
        designation.setDepartment(department);
        designation.setIsActive(1);
        entityManager.persist(designation);
        entityManager.flush();

        List<Designation> results = designationRepository.findByDepartmentId_DepartmentIdAndIsActive(department.getDepartment_id(), 1);
        assertThat(results).hasSize(1);
    }

    @Test
    void testFindByIsActive() {
        Designation designation = new Designation();
        designation.setDesignation_name("Software Engineer");
        designation.setDepartment(department);
        designation.setIsActive(1);
        entityManager.persist(designation);
        entityManager.flush();

        List<Designation> results = designationRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindDesignationsByEmpType() {
        Designation designation = new Designation();
        designation.setDesignation_name("Software Engineer");
        designation.setDepartment(department);
        designation.setIsActive(1);
        entityManager.persist(designation);
        entityManager.flush();

        List<Designation> results = designationRepository.findDesignationsByEmpType(empType.getEmp_type_id());
        assertThat(results).isNotEmpty();
        
        results = designationRepository.findDesignationsByEmpType(null);
        assertThat(results).isNotEmpty();
    }
}
