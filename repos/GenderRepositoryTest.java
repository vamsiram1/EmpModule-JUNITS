package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Gender;

@DataJpaTest
@ActiveProfiles("test")
public class GenderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private GenderRepository genderRepository;

    @Test
    void testFindByIdAndIsActive() {
        Gender gender = new Gender();
        gender.setGender_id(1);
        gender.setGenderName("Male");
        gender.setIsActive(1);
        entityManager.persist(gender);
        entityManager.flush();

        Optional<Gender> found = genderRepository.findByIdAndIsActive(1, 1);
        assertThat(found).isPresent();
        assertThat(found.get().getGenderName()).isEqualTo("Male");

        found = genderRepository.findByIdAndIsActive(1, 0);
        assertThat(found).isNotPresent();
    }
}
