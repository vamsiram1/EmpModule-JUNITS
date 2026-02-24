package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Role;

@DataJpaTest
@ActiveProfiles("test")
public class RoleRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void testFindByIsActive() {
        Role role = new Role();
        role.setRoleName("ADMIN");
        role.setIsActive(1);
        entityManager.persist(role);
        entityManager.flush();

        List<Role> results = roleRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByRoleName() {
        Role role = new Role();
        role.setRoleName("ADMIN");
        role.setIsActive(1);
        entityManager.persist(role);
        entityManager.flush();

        Role found = roleRepository.findByRoleName("ADMIN");
        assertThat(found).isNotNull();
    }
}
