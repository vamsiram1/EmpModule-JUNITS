package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.dto.GenericDropdownDTO;
import com.employee.entity.Stream;

@DataJpaTest
@ActiveProfiles("test")
public class StreamRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StreamRepository streamRepository;

    @Test
    void testFindAllActiveStreams() {
        Stream stream = new Stream();
        stream.setStreamName("MPC");
        stream.setIsActive(1);
        entityManager.persist(stream);
        entityManager.flush();

        List<GenericDropdownDTO> results = streamRepository.findAllActiveStreams();
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getName()).isEqualTo("MPC");
    }
}
