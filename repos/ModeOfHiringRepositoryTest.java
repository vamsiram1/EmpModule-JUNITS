package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.ModeOfHiring;

@DataJpaTest
@ActiveProfiles("test")
public class ModeOfHiringRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ModeOfHiringRepository modeOfHiringRepository;

    @Test
    void testFindByIdAndIsActive() {
        ModeOfHiring moh = new ModeOfHiring();
        moh.setMode_of_hiring_name("Direct");
        moh.setIsActive(1);
        moh = entityManager.persist(moh);
        entityManager.flush();

        Optional<ModeOfHiring> found = modeOfHiringRepository.findByIdAndIsActive(moh.getMode_of_hiring_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByIsActive() {
        ModeOfHiring moh = new ModeOfHiring();
        moh.setMode_of_hiring_name("Direct");
        moh.setIsActive(1);
        entityManager.persist(moh);
        entityManager.flush();

        List<ModeOfHiring> results = modeOfHiringRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
