package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.State;

@DataJpaTest
@ActiveProfiles("test")
public class StateRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StateRepository stateRepository;

    @Test
    void testBasicCrud() {
        State state = new State();
        state.setStateId(1);
        state.setStateName("Telangana");
        entityManager.persist(state);
        entityManager.flush();

        Optional<State> found = stateRepository.findById(1);
        assertThat(found).isPresent();
    }
}
