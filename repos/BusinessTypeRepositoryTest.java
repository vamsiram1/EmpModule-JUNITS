package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.BusinessType;

@DataJpaTest
@ActiveProfiles("test")
public class BusinessTypeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BusinessTypeRepository businessTypeRepository;

    @Test
    void testFindByBusinessTypeNameIgnoreCase() {
        BusinessType type = new BusinessType();
        type.setBusinessTypeName("Coaching");
        entityManager.persist(type);
        entityManager.flush();

        Optional<BusinessType> found = businessTypeRepository.findByBusinessTypeNameIgnoreCase("COACHING");
        assertThat(found).isPresent();
        assertThat(found.get().getBusinessTypeName()).isEqualTo("Coaching");
    }
}
