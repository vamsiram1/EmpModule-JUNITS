package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Category;

@DataJpaTest
@ActiveProfiles("test")
public class CategoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void testFindByIdAndIsActive() {
        Category category = new Category();
        category.setCategory_name("Teaching");
        category.setIsActive(1);
        category = entityManager.persist(category);
        entityManager.flush();

        Optional<Category> found = categoryRepository.findByIdAndIsActive(category.getCategory_id(), 1);
        assertThat(found).isPresent();
        assertThat(found.get().getCategory_name()).isEqualTo("Teaching");

        found = categoryRepository.findByIdAndIsActive(category.getCategory_id(), 0);
        assertThat(found).isNotPresent();
    }

    @Test
    void testFindByIsActive() {
        Category category = new Category();
        category.setCategory_name("Teaching");
        category.setIsActive(1);
        entityManager.persist(category);
        
        Category category2 = new Category();
        category2.setCategory_name("Non-Teaching");
        category2.setIsActive(0);
        entityManager.persist(category2);
        
        entityManager.flush();

        List<Category> activeCategories = categoryRepository.findByIsActive(1);
        assertThat(activeCategories).hasSize(1);
        assertThat(activeCategories.get(0).getCategory_name()).isEqualTo("Teaching");
    }
}
