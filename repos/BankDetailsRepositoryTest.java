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

import com.employee.entity.BankDetails;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;

@DataJpaTest
@ActiveProfiles("test")
public class BankDetailsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BankDetailsRepository bankDetailsRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {
        // Create necessary dependencies for Employee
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

        // Create Employee
        employee = new Employee();
        employee.setFirst_name("John");
        employee.setLast_name("Doe");
        employee.setEmail("john.doe@example.com");
        employee.setPrimary_mobile_no(1234567890L);
        employee.setIs_active(1);
        employee.setPayRollId("PAY123");
        employee.setEmp_check_list_status_id(checkListStatus);
        employee.setEmp_status_id(status);
        employee.setCreated_by(1);
        employee.setCreated_date(LocalDateTime.now());
        
        employee = entityManager.persist(employee);

        // Create BankDetails
        BankDetails bankDetails = new BankDetails();
        bankDetails.setAccType("SAVINGS");
        bankDetails.setBankName("Test Bank");
        bankDetails.setBankBranch("Test Branch");
        bankDetails.setBankHolderName("John Doe");
        bankDetails.setAccNo(123456789L);
        bankDetails.setIfscCode("TEST0001");
        bankDetails.setIsActive(1);
        bankDetails.setEmpId(employee);
        bankDetails.setCreatedBy(1);
        bankDetails.setCreatedDate(LocalDateTime.now());
        
        entityManager.persist(bankDetails);
        entityManager.flush();
    }

    @Test
    void testFindByEmpId_Emp_id() {
        List<BankDetails> results = bankDetailsRepository.findByEmpId_Emp_id(employee.getEmp_id());
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getEmpId().getEmp_id()).isEqualTo(employee.getEmp_id());
    }

    @Test
    void testFindByEmpIdAndIsActive() {
        List<BankDetails> results = bankDetailsRepository.findByEmpIdAndIsActive(employee.getEmp_id(), 1);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getIsActive()).isEqualTo(1);
        
        results = bankDetailsRepository.findByEmpIdAndIsActive(employee.getEmp_id(), 0);
        assertThat(results).isEmpty();
    }

    @Test
    void testFindActiveBankDetailsByEmpId() {
        List<BankDetails> results = bankDetailsRepository.findActiveBankDetailsByEmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getIsActive()).isEqualTo(1);
    }

    @Test
    void testFindByEmployeePayrollId() {
        List<BankDetails> results = bankDetailsRepository.findByEmployeePayrollId("PAY123");
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getEmpId().getPayRollId()).isEqualTo("PAY123");
    }

    @Test
    void testFindByEmpId_EmpId() {
        List<BankDetails> results = bankDetailsRepository.findByEmpId_EmpId(employee.getEmp_id());
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getEmpId().getEmp_id()).isEqualTo(employee.getEmp_id());
    }
}
