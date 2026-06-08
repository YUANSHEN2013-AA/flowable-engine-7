/* Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.flowable.test.spring.boot.process;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "flowable.async-executor.max-job-age=PT15M"
})
public class MaxJobAgeSpringBootTest {

    @EnableAutoConfiguration
    static class TestConfiguration {
    }

    @Autowired
    private ProcessEngine processEngine;

    @Test
    public void testMaxJobAgeConfigured() {
        ProcessEngineConfiguration engineConfiguration = processEngine.getProcessEngineConfiguration();

        assertThat(engineConfiguration.getAsyncExecutorMaxJobAge())
            .isEqualTo(Duration.ofMinutes(15));
    }
}