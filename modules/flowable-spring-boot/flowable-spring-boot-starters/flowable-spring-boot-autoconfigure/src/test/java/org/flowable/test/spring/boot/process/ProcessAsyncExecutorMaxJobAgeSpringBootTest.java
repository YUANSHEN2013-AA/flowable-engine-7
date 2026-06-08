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
import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.flowable.engine.ManagementService;
import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.flowable.job.api.Job;
import org.flowable.job.service.JobService;
import org.flowable.job.service.impl.cmd.AcquireJobsCmd;
import org.flowable.job.service.impl.persistence.entity.JobEntity;
import org.flowable.job.service.impl.persistence.entity.JobEntityImpl;
import org.flowable.spring.boot.FlowableProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    classes = ProcessAsyncExecutorMaxJobAgeSpringBootTest.TestApplication.class,
    properties = {
        "flowable.check-process-definitions=false",
        "flowable.async-executor-activate=false",
        "flowable.async-executor.max-job-age=PT2H",
        "flowable.process.async.executor.max-job-age=PT30M"
    }
)
class ProcessAsyncExecutorMaxJobAgeSpringBootTest {

    @Autowired
    private FlowableProperties flowableProperties;

    @Autowired
    private ProcessEngineConfigurationImpl processEngineConfiguration;

    @Autowired
    private ManagementService managementService;

    @AfterEach
    void tearDown() {
        processEngineConfiguration.getClock().reset();
        List<Job> jobs = managementService.createJobQuery().list();
        if (!jobs.isEmpty()) {
            processEngineConfiguration.getCommandExecutor().execute(commandContext -> {
                JobService jobService = processEngineConfiguration.getJobServiceConfiguration().getJobService();
                for (Job job : jobs) {
                    jobService.deleteJob((JobEntity) job);
                }
                return null;
            });
        }
    }

    @Test
    void maxJobAgeBindsOverridesAndAffectsAcquisition() {
        Instant now = Instant.parse("2026-06-08T10:15:30Z");
        processEngineConfiguration.getClock().setCurrentTime(Date.from(now));

        String freshJobId = createAsyncJob(Date.from(now.minus(Duration.ofMinutes(15))), "fresh-job");
        String oldJobId = createAsyncJob(Date.from(now.minus(Duration.ofMinutes(45))), "old-job");

        assertThat(flowableProperties.getAsyncExecutor().getMaxJobAge()).isEqualTo(Duration.ofHours(2));
        assertThat(processEngineConfiguration.getAsyncExecutorConfiguration().getMaxJobAge()).isEqualTo(Duration.ofMinutes(30));

        List<?> acquiredJobs = processEngineConfiguration.getCommandExecutor().execute(new AcquireJobsCmd(processEngineConfiguration.getAsyncExecutor()));

        assertThat(acquiredJobs)
            .extracting(job -> ((JobEntity) job).getId())
            .containsExactly(freshJobId);

        Job freshJob = managementService.createJobQuery().jobId(freshJobId).singleResult();
        Job oldJob = managementService.createJobQuery().jobId(oldJobId).singleResult();

        assertThat(((JobEntity) freshJob).getLockOwner()).isNotNull();
        assertThat(((JobEntity) oldJob).getLockOwner()).isNull();
    }

    protected String createAsyncJob(Date createTime, String jobHandlerConfiguration) {
        return processEngineConfiguration.getCommandExecutor().execute(commandContext -> {
            JobService jobService = processEngineConfiguration.getJobServiceConfiguration().getJobService();
            JobEntity job = new JobEntityImpl();
            job.setJobType(JobEntity.JOB_TYPE_MESSAGE);
            job.setJobHandlerType("spring-boot-max-job-age");
            job.setJobHandlerConfiguration(jobHandlerConfiguration);
            job.setRetries(1);
            job.setCreateTime(createTime);
            jobService.scheduleAsyncJob(job);
            return job.getId();
        });
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication {
    }
}
