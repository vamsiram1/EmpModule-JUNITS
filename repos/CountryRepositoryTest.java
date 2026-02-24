package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Country;

@DataJpaTest
@ActiveProfiles("test")
public class CountryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CountryRepository countryRepository;

    @Test
    void testBasicCrud() {
        Country country = new Country();
        country.setCountryId(1);
        country.setCountryName("India");
        entityManager.persist(country);
        entityManager.flush();

        Optional<Country> found = countryRepository.findById(1);
        assertThat(found).isPresent();
    }
}
