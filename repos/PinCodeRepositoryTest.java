package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.District;
import com.employee.entity.PinCode;
import com.employee.entity.State;

@DataJpaTest
@ActiveProfiles("test")
public class PinCodeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PinCodeRepository pinCodeRepository;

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
        district = entityManager.persist(district);

        PinCode pin = new PinCode();
        pin.setPin_code_id(1);
        pin.setPin_code(500001);
        pin.setOffice_name("GPO");
        pin.setState(state);
        pin.setDistrict(district);
        entityManager.persist(pin);
        entityManager.flush();

        Optional<PinCode> found = pinCodeRepository.findById(1);
        assertThat(found).isPresent();
    }
}
