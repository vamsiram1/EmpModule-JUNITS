package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.BloodGroup;

@DataJpaTest
@ActiveProfiles("test")
public class BloodGroupRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BloodGroupRepository bloodGroupRepository;

    @Test
    void testFindByIdAndIsActive() {
        BloodGroup bloodGroup = new BloodGroup();
        bloodGroup.setBloodGroupId(1);
        bloodGroup.setBloodGroupName("A+");
        bloodGroup.setIsActive(1);
        bloodGroup.setCreatedBy(1);
        bloodGroup.setCreatedDate(LocalDateTime.now());
        
        entityManager.persist(bloodGroup);
        entityManager.flush();

        Optional<BloodGroup> found = bloodGroupRepository.findByIdAndIsActive(1, 1);
        assertThat(found).isPresent();
        assertThat(found.get().getBloodGroupName()).isEqualTo("A+");

        found = bloodGroupRepository.findByIdAndIsActive(1, 0);
        assertThat(found).isNotPresent();
    }
}
