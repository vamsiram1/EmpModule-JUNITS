package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.JoiningAs;

@DataJpaTest
@ActiveProfiles("test")
public class JoiningAsRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JoiningAsRepository joiningAsRepository;

    @Test
    void testFindByIdAndIsActive() {
        JoiningAs ja = new JoiningAs();
        ja.setJoin_type("Fresher");
        ja.setIsActive(1);
        ja = entityManager.persist(ja);
        entityManager.flush();

        Optional<JoiningAs> found = joiningAsRepository.findByIdAndIsActive(ja.getJoin_type_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByIsActive() {
        JoiningAs ja = new JoiningAs();
        ja.setJoin_type("Fresher");
        ja.setIsActive(1);
        entityManager.persist(ja);
        entityManager.flush();

        List<JoiningAs> results = joiningAsRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
