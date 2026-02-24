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

import com.employee.dto.CampusContactDTO;
import com.employee.entity.Campus;
import com.employee.entity.CampusContact;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class CampusContactRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CampusContactRepository campusContactRepository;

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

        CampusContact contact = new CampusContact();
        contact.setCmpsId(campus);
        contact.setEmpId(employee);
        contact.setEmpName("John Doe");
        contact.setDesignation("Manager");
        contact.setContactNo(1234567890L);
        contact.setEmail("john.doe@example.com");
        contact.setIsActive(1);
        entityManager.persist(contact);
        
        entityManager.flush();
    }

    @Test
    void testFindActiveContactsByCampusId() {
        List<CampusContactDTO> results = campusContactRepository.findActiveContactsByCampusId(1);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getEmpName()).isEqualTo("John Doe");
    }

    @Test
    void testFindByCmpsIdAndDesignation() {
        Optional<CampusContact> found = campusContactRepository.findByCmpsIdAndDesignation(campus, "Manager");
        assertThat(found).isPresent();
    }

    @Test
    void testFindByCmpsIds() {
        List<CampusContact> results = campusContactRepository.findByCmpsIds(1);
        assertThat(results).isNotEmpty();
    }
}
