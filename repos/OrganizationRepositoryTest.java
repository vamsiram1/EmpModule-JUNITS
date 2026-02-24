package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Organization;

@DataJpaTest
@ActiveProfiles("test")
public class OrganizationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Test
    void testFindByIsActiveAndPayrollCodeIsNotNullAndPayrollMaxNoIsNotNull() {
        Organization org = new Organization();
        org.setOrganizationId(1);
        org.setOrganizationName("Test Org");
        org.setIsActive(1);
        org.setPayrollCode(1001L);
        org.setPayrollMaxNo(500L);
        entityManager.persist(org);
        entityManager.flush();

        List<Organization> results = organizationRepository.findByIsActiveAndPayrollCodeIsNotNullAndPayrollMaxNoIsNotNull(1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindById() {
        Organization org = new Organization();
        org.setOrganizationId(1);
        org.setOrganizationName("Test Org");
        org.setIsActive(1);
        entityManager.persist(org);
        entityManager.flush();

        Optional<Organization> found = organizationRepository.findById(1);
        assertThat(found).isPresent();
    }
}
