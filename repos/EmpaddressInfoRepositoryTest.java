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

import com.employee.dto.AddressResponseDTO;
import com.employee.entity.City;
import com.employee.entity.Country;
import com.employee.entity.District;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.EmployeeStatus;
import com.employee.entity.State;

@DataJpaTest
@ActiveProfiles("test")
public class EmpaddressInfoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpaddressInfoRepository empaddressInfoRepository;

    private Employee employee;
    private City city;
    private Country country;
    private State state;
    private District district;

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

        country = new Country();
        country.setCountryId(1);
        country.setCountryName("India");
        country = entityManager.persist(country);

        state = new State();
        state.setStateId(1);
        state.setStateName("Telangana");
        state = entityManager.persist(state);

        district = new District();
        district.setDistrictId(1);
        district.setDistrictName("Hyderabad");
        district.setState(state);
        district = entityManager.persist(district);

        city = new City();
        city.setCityId(1);
        city.setCityName("Hyderabad City");
        city.setDistrict(district);
        city = entityManager.persist(city);

        EmpaddressInfo addr = new EmpaddressInfo();
        addr.setEmp_id(employee);
        addr.setAddrs_type("PRESENT");
        addr.setHouse_no("123");
        addr.setLandmark("Near Park");
        addr.setPostal_code("500001");
        addr.setCountry_id(country);
        addr.setState_id(state);
        addr.setCity_id(city);
        addr.setDistrict_id(district);
        addr.setIs_active(1);
        addr.setCreated_date(LocalDateTime.now());
        entityManager.persist(addr);
        
        entityManager.flush();
    }

    @Test
    void testFindByEmpId_PayrollId() {
        List<EmpaddressInfo> results = empaddressInfoRepository.findByEmpId_PayrollId("PERM001");
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByEmployeeEntity() {
        List<EmpaddressInfo> results = empaddressInfoRepository.findByEmployeeEntity(employee);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindAddressesByTempPayrollId() {
        List<AddressResponseDTO> results = empaddressInfoRepository.findAddressesByTempPayrollId("TEMP001");
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getHouseNo()).isEqualTo("123");
    }
}
