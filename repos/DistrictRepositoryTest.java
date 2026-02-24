package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.District;
import com.employee.entity.State;

@DataJpaTest
@ActiveProfiles("test")
public class DistrictRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DistrictRepository districtRepository;

    @Test
    void testBasicCrud() {
        State state = new State();
        state.setStateId(1);
        state.setStateName("Telangana");
        state = entityManager.persist(state);

        District district = new District();
        district.setDistrictId(1);
        district.setDistrictName("Hyderabad");
        district.setState(state);
        entityManager.persist(district);
        entityManager.flush();

        Optional<District> found = districtRepository.findById(1);
        assertThat(found).isPresent();
    }
}
