package org.flowable.test.spring.boot.process;

import java.time.Duration;

import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "flowable.async-executor.max-job-age=PT15M"
})
public class MaxJobAgeSpringBootTest {

    @SpringBootApplication(proxyBeanMethods = false)
    static class Configuration {
    }

    @Autowired
    private ProcessEngine processEngine;

    @Test
    public void testMaxJobAgeConfigured() {
        ProcessEngineConfiguration engineConfiguration = processEngine.getProcessEngineConfiguration();
        
        // Verify the configuration actually takes effect
        assertThat(engineConfiguration.getAsyncExecutorMaxJobAge())
            .isEqualTo(Duration.ofMinutes(15));
    }
}
