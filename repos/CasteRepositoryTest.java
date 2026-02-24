package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Caste;

@DataJpaTest
@ActiveProfiles("test")
public class CasteRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CasteRepository casteRepository;

    @Test
    void testSaveAndFind() {
        Caste caste = new Caste();
        caste.setCaste_id(1);
        caste.setCaste_type("General");
        
        entityManager.persist(caste);
        entityManager.flush();

        Optional<Caste> found = casteRepository.findById(1);
        assertThat(found).isPresent();
        assertThat(found.get().getCaste_type()).isEqualTo("General");
    }
}
