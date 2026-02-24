package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpDocType;

@DataJpaTest
@ActiveProfiles("test")
public class EmpDocTypeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpDocTypeRepository empDocTypeRepository;

    @Test
    void testFindByDocName() {
        EmpDocType type = new EmpDocType();
        type.setDoc_name("Aadhar");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        Optional<EmpDocType> found = empDocTypeRepository.findByDocName("Aadhar");
        assertThat(found).isPresent();
    }

    @Test
    void testFindByDocNameAndIsActive() {
        EmpDocType type = new EmpDocType();
        type.setDoc_name("Aadhar");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        Optional<EmpDocType> found = empDocTypeRepository.findByDocNameAndIsActive("Aadhar", 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByDocTypeAndIsActive() {
        EmpDocType type = new EmpDocType();
        type.setDoc_name("Aadhar");
        type.setDoc_type("ID_PROOF");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        List<EmpDocType> results = empDocTypeRepository.findByDocTypeAndIsActive("ID_PROOF");
        assertThat(results).isNotEmpty();
    }

    @Test
    void testFindByIsActive() {
        EmpDocType type = new EmpDocType();
        type.setDoc_name("Aadhar");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        List<EmpDocType> results = empDocTypeRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
