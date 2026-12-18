package com.culturalheritage;

import com.culturalheritage.mapper.BootstrapMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bootstrap;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class ApplicationTest {

    @Test
    void executesXmlMapper(@Autowired BootstrapMapper mapper) {
        assertEquals(1, mapper.selectOne());
    }
}
