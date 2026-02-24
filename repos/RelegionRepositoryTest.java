package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Religion;

@DataJpaTest
@ActiveProfiles("test")
public class RelegionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RelegionRepository relegionRepository;

    @Test
    void testBasicCrud() {
        Religion r = new Religion();
        r.setReligion_id(1);
        r.setReligion_type("Hindu");
        entityManager.persist(r);
        entityManager.flush();

        Optional<Religion> found = relegionRepository.findById(1);
        assertThat(found).isPresent();
    }
}
