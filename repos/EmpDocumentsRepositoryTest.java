package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpDocType;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class EmpDocumentsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpDocumentsRepository empDocumentsRepository;

    private Employee employee;
    private EmpDocType docType;
    private EmpExperienceDetails experience;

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
        employee = entityManager.persist(employee);

        docType = new EmpDocType();
        docType.setDoc_name("Aadhar");
        docType.setIs_active(1);
        docType = entityManager.persist(docType);

        experience = new EmpExperienceDetails();
        experience.setEmployee_id(employee);
        experience.setPre_organigation_name("Prev Org");
        experience.setDate_of_join(Date.valueOf("2020-01-01"));
        experience.setDate_of_leave(Date.valueOf("2022-01-01"));
        experience.setDesignation("Developer");
        experience.setLeaving_reason("Better opportunity");
        experience.setNature_of_duties("Coding");
        experience.setCompany_addr("Hyderabad");
        experience.setGross_salary(50000);
        experience.setIs_active(1);
        experience.setCreated_date(LocalDateTime.now());
        experience = entityManager.persist(experience);

        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_id(employee);
        doc.setEmp_doc_type_id(docType);
        doc.setEmp_exp_detl_id(experience);
        doc.setDoc_path("/path/to/aadhar.pdf");
        doc.setIs_active(1);
        doc.setCreated_date(LocalDateTime.now());
        entityManager.persist(doc);
        
        entityManager.flush();
    }

    @Test
    void testFindByEmpIdAndIsActive() {
        List<EmpDocuments> results = empDocumentsRepository.findByEmpIdAndIsActive(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmpIdAndDocTypeId() {
        List<EmpDocuments> results = empDocumentsRepository.findByEmpIdAndDocTypeId(employee.getEmp_id(), docType.getDoc_type_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindExistingExperienceDoc() {
        Optional<EmpDocuments> found = empDocumentsRepository.findExistingExperienceDoc(experience.getEmp_exp_detl_id(), docType.getDoc_type_id(), "/path/to/aadhar.pdf");
        assertThat(found).isPresent();
    }

    @Test
    void testFindByExperienceId() {
        List<EmpDocuments> results = empDocumentsRepository.findByExperienceId(experience.getEmp_exp_detl_id());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmpIdAndPathPattern() {
        Optional<EmpDocuments> found = empDocumentsRepository.findByEmpIdAndPathPattern(employee.getEmp_id(), "%aadhar%");
        assertThat(found).isPresent();
    }

    @Test
    void testFindByEmpIdAndDocName() {
        List<EmpDocuments> results = empDocumentsRepository.findByEmpIdAndDocName(employee.getEmp_id(), "Aadhar");
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindGeneralDocumentsByEmpId() {
        // Create a general doc (no experience)
        EmpDocuments doc2 = new EmpDocuments();
        doc2.setEmp_id(employee);
        doc2.setEmp_doc_type_id(docType);
        doc2.setDoc_path("GENERAL_DOC.pdf");
        doc2.setIs_active(1);
        doc2.setCreated_date(LocalDateTime.now());
        entityManager.persist(doc2);
        entityManager.flush();

        List<EmpDocuments> results = empDocumentsRepository.findGeneralDocumentsByEmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
    }
}
