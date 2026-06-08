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
package org.flowable.test.spring.boot.asyncexecutor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.flowable.job.service.impl.asyncexecutor.AsyncExecutor;
import org.flowable.spring.boot.ProcessEngineAutoConfiguration;
import org.flowable.spring.boot.ProcessEngineServicesAutoConfiguration;
import org.flowable.spring.boot.asyncexecutor.FlowableAsyncExecutorAutoConfiguration;
import org.flowable.spring.job.service.SpringAsyncExecutor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;

/**
 * Tests for the Flowable async executor auto-configuration.
 *
 * @author Flowable
 */
public class FlowableAsyncExecutorAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    ProcessEngineServicesAutoConfiguration.class,
                    ProcessEngineAutoConfiguration.class,
                    FlowableAsyncExecutorAutoConfiguration.class,
                    DataSourceTransactionManagerAutoConfiguration.class,
                    DataSourceAutoConfiguration.class,
                    TransactionAutoConfiguration.class
            ));

    @Test
    void defaultMaxJobAgeConfiguration() {
        contextRunner.run(context -> {
            assertThat(context)
                    .hasSingleBean(ProcessEngine.class)
                    .hasSingleBean(ProcessEngineConfigurationImpl.class);

            ProcessEngineConfigurationImpl configuration = context.getBean(ProcessEngineConfigurationImpl.class);
            SpringAsyncExecutor executor = (SpringAsyncExecutor) configuration.getAsyncExecutor();

            assertThat(executor.getMaxJobAge()).isEqualTo(Duration.ofHours(24));
        });
    }

    @Test
    void customMaxJobAgeConfiguration() {
        contextRunner
                .withPropertyValues(
                        "flowable.async-executor.max-job-age=PT48H"
                )
                .run(context -> {
                    assertThat(context)
                            .hasSingleBean(ProcessEngine.class)
                            .hasSingleBean(ProcessEngineConfigurationImpl.class);

                    ProcessEngineConfigurationImpl configuration = context.getBean(ProcessEngineConfigurationImpl.class);
                    SpringAsyncExecutor executor = (SpringAsyncExecutor) configuration.getAsyncExecutor();

                    assertThat(executor.getMaxJobAge()).isEqualTo(Duration.ofHours(48));
                });
    }

    @Test
    void customMaxJobAgeConfigurationWithMillis() {
        contextRunner
                .withPropertyValues(
                        "flowable.async-executor.max-job-age-in-millis=172800000"
                )
                .run(context -> {
                    assertThat(context)
                            .hasSingleBean(ProcessEngine.class)
                            .hasSingleBean(ProcessEngineConfigurationImpl.class);

                    ProcessEngineConfigurationImpl configuration = context.getBean(ProcessEngineConfigurationImpl.class);
                    SpringAsyncExecutor executor = (SpringAsyncExecutor) configuration.getAsyncExecutor();

                    assertThat(executor.getMaxJobAge()).isEqualTo(Duration.ofHours(48));
                });
    }

    @Test
    void maxJobAgeConfigurationOverride() {
        contextRunner
                .withPropertyValues(
                        "flowable.async-executor.max-job-age=PT2H",
                        "flowable.process.async.executor.max-job-age=PT6H"
                )
                .run(context -> {
                    assertThat(context)
                            .hasSingleBean(ProcessEngine.class)
                            .hasSingleBean(ProcessEngineConfigurationImpl.class);

                    ProcessEngineConfigurationImpl configuration = context.getBean(ProcessEngineConfigurationImpl.class);
                    SpringAsyncExecutor executor = (SpringAsyncExecutor) configuration.getAsyncExecutor();

                    assertThat(executor.getMaxJobAge()).isEqualTo(Duration.ofHours(6));
                });
    }
}
