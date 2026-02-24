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

import com.employee.dto.CampusDto;
import com.employee.dto.GenericDropdownDTO;
import com.employee.entity.BusinessType;
import com.employee.entity.Campus;
import com.employee.entity.City;
import com.employee.entity.District;
import com.employee.entity.State;

@DataJpaTest
@ActiveProfiles("test")
public class CampusRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CampusRepository campusRepository;

    private City city;
    private BusinessType businessType;

    @BeforeEach
    void setUp() {
        State state = new State();
        state.setStateId(1);
        state.setStateName("Telangana");
        state = entityManager.persist(state);

        District district = new District();
        district.setDistrictId(1);
        district.setDistrictName("Hyderabad");
        district.setState(state);
        district = entityManager.persist(district);

        city = new City();
        city.setCityId(1);
        city.setCityName("Hyderabad City");
        city.setDistrict(district);
        city = entityManager.persist(city);

        businessType = new BusinessType();
        businessType.setBusinessTypeName("Corporate");
        businessType = entityManager.persist(businessType);

        Campus campus = new Campus();
        campus.setCampusName("Main Campus");
        campus.setIsActive(1);
        campus.setCity(city);
        campus.setBusinessType(businessType);
        campus.setCode(1);
        campus.setCmps_code("CMP001");
        campus = entityManager.persist(campus);
        
        entityManager.flush();
    }

    @Test
    void testFindAllWithCodeNotNull() {
        List<Campus> results = campusRepository.findAllWithCodeNotNull();
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByCampusIdAndIsActive() {
        Campus campus = campusRepository.findAll().get(0);
        Optional<Campus> found = campusRepository.findByCampusIdAndIsActive(campus.getCampusId(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindActiveCampusById() {
        Campus campus = campusRepository.findAll().get(0);
        Optional<CampusDto> found = campusRepository.findActiveCampusById(campus.getCampusId());
        assertThat(found).isPresent();
        assertThat(found.get().getCampusName()).isEqualTo("Main Campus");
    }

    @Test
    void testFindCampusDropdownByCityAndBusinessId() {
        List<GenericDropdownDTO> results = campusRepository.findCampusDropdownByCityAndBusinessId(city.getCityId(), businessType.getBusinessTypeId());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByIsActive() {
        List<Campus> results = campusRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindCampusesByCityId() {
        List<Campus> results = campusRepository.findCampusesByCityId(city.getCityId());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByIsActiveAndBusinessId() {
        List<GenericDropdownDTO> results = campusRepository.findByIsActiveAndBusinessId(1, businessType.getBusinessTypeId());
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByIsActiveAndBusinessName() {
        List<GenericDropdownDTO> results = campusRepository.findByIsActiveAndBusinessName(1, "Corporate");
        assertThat(results).isNotEmpty();
    }
}
