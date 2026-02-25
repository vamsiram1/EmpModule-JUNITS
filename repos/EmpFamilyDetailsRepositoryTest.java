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

import com.employee.dto.FamilyDetailsDTO;
import com.employee.entity.BloodGroup;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;
import com.employee.entity.Gender;
import com.employee.entity.Relation;

@DataJpaTest
@ActiveProfiles("test")
public class EmpFamilyDetailsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpFamilyDetailsRepository empFamilyDetailsRepository;

    private Employee employee;
    private Gender gender;
    private BloodGroup bloodGroup;
    private Relation relation;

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

        gender = new Gender();
        gender.setGender_id(1);
        gender.setGenderName("Female");
        gender.setIsActive(1);
        entityManager.persist(gender);

        bloodGroup = new BloodGroup();
        bloodGroup.setBloodGroupId(1);
        bloodGroup.setBloodGroupName("O+");
        bloodGroup.setIsActive(1);
        bloodGroup.setCreatedBy(1);
        bloodGroup.setCreatedDate(LocalDateTime.now());
        entityManager.persist(bloodGroup);

        relation = new Relation();
        relation.setStudentRelationId(1);
        relation.setStudentRelationType("Mother");
        relation.setIsActive(1);
        entityManager.persist(relation);

        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setEmp_id(employee);
        family.setFullName("Jane Doe");
        family.setOccupation("Housewife");
        family.setGender_id(gender);
        family.setBlood_group_id(bloodGroup);
        family.setNationality("Indian");
        family.setRelation_id(relation);
        family.setIs_active(1);
        family.setCreated_by(1);
        family.setCreated_date(LocalDateTime.now());
        entityManager.persist(family);
        
        entityManager.flush();
    }

    @Test
    void testFindFamilyDetailsByPayrollId() {
        List<FamilyDetailsDTO> results = empFamilyDetailsRepository.findFamilyDetailsByPayrollId("TEMP001", 1);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getName()).isEqualTo("Jane Doe");
    }

    @Test
    void testFindFamilyDetailsByEmpId() {
        List<EmpFamilyDetails> results = empFamilyDetailsRepository.findFamilyDetailsByEmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmp_id_PayrollIdAndIsActive() {
        List<EmpFamilyDetails> results = empFamilyDetailsRepository.findByEmp_id_PayrollIdAndIsActive("PERM001", 1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmp_id_EmpId() {
        List<EmpFamilyDetails> results = empFamilyDetailsRepository.findByEmp_id_EmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmployeeEntity() {
        List<EmpFamilyDetails> results = empFamilyDetailsRepository.findByEmployeeEntity(employee);
        assertThat(results).isNotEmpty();
    }
}
