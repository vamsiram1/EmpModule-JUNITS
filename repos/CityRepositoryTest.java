package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.City;
import com.employee.entity.District;

@DataJpaTest
@ActiveProfiles("test")
public class CityRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CityRepository cityRepository;

    @Test
    void testFindByDistrictId() {
        District district = new District();
        district.setDistrictId(1);
        district.setDistrictName("Test District");
        district = entityManager.persist(district);

        City city = new City();
        city.setCityId(1);
        city.setCityName("Test City");
        city.setDistrict(district);
        entityManager.persist(city);
        
        entityManager.flush();

        List<City> cities = cityRepository.findByDistrictId(1);
        assertThat(cities).hasSize(1);
        assertThat(cities.get(0).getCityName()).isEqualTo("Test City");
    }
}
