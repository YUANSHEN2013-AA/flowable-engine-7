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
package org.flowable.job.service.impl.cmd;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.flowable.common.engine.impl.Page;
import org.flowable.common.engine.impl.interceptor.Command;
import org.flowable.common.engine.impl.interceptor.CommandContext;
import org.flowable.job.service.JobServiceConfiguration;
import org.flowable.job.service.impl.asyncexecutor.AbstractAsyncExecutor;
import org.flowable.job.service.impl.asyncexecutor.AsyncExecutor;
import org.flowable.job.service.impl.persistence.entity.JobInfoEntity;
import org.flowable.job.service.impl.persistence.entity.JobInfoEntityManager;

/**
 * @author Tijs Rademakers
 * @author Joram Barrez
 * @author Filip Hrisafov
 */
public class AcquireJobsCmd implements Command<List<? extends JobInfoEntity>> {

    protected AsyncExecutor asyncExecutor;
    protected int remainingCapacity;
    protected JobInfoEntityManager<? extends JobInfoEntity> jobEntityManager;

    public AcquireJobsCmd(AsyncExecutor asyncExecutor) {
        this(asyncExecutor, Integer.MAX_VALUE, asyncExecutor.getJobServiceConfiguration().getJobEntityManager());
    }

    public AcquireJobsCmd(AsyncExecutor asyncExecutor, int remainingCapacity, JobInfoEntityManager<? extends JobInfoEntity> jobEntityManager) {
        this.asyncExecutor = asyncExecutor;
        this.remainingCapacity = remainingCapacity;
        this.jobEntityManager = jobEntityManager;
    }

    @Override
    public List<? extends JobInfoEntity> execute(CommandContext commandContext) {
        int maxResults = Math.min(remainingCapacity, asyncExecutor.getMaxAsyncJobsDuePerAcquisition());
        List<String> enabledCategories = asyncExecutor.getJobServiceConfiguration().getEnabledJobCategories();
        List<? extends JobInfoEntity> jobs = findJobsToExecute(enabledCategories, maxResults);

        for (JobInfoEntity job : jobs) {
            lockJob(job, asyncExecutor.getAsyncJobLockTimeInMillis(), asyncExecutor.getJobServiceConfiguration());
        }

        return jobs;
    }

    protected List<? extends JobInfoEntity> findJobsToExecute(List<String> enabledCategories, int maxResults) {
        Duration maxJobAge = getMaxJobAge();
        if (maxJobAge == null || maxJobAge.isZero() || maxJobAge.isNegative()) {
            return jobEntityManager.findJobsToExecute(enabledCategories, new Page(0, maxResults));
        }

        Date minCreateTime = Date.from(asyncExecutor.getJobServiceConfiguration().getClock().getCurrentTime().toInstant().minus(maxJobAge));
        List<JobInfoEntity> jobs = new ArrayList<>(maxResults);
        int start = 0;

        while (jobs.size() < maxResults) {
            int pageSize = maxResults - jobs.size();
            List<? extends JobInfoEntity> pagedJobs = jobEntityManager.findJobsToExecute(enabledCategories, new Page(start, pageSize));
            if (pagedJobs.isEmpty()) {
                break;
            }

            for (JobInfoEntity job : pagedJobs) {
                if (isJobEligible(job, minCreateTime)) {
                    jobs.add(job);
                }
            }

            if (pagedJobs.size() < pageSize) {
                break;
            }

            start += pagedJobs.size();
        }

        return jobs;
    }

    protected boolean isJobEligible(JobInfoEntity job, Date minCreateTime) {
        Date createTime = job.getCreateTime();
        return createTime == null || !createTime.before(minCreateTime);
    }

    protected Duration getMaxJobAge() {
        if (asyncExecutor instanceof AbstractAsyncExecutor abstractAsyncExecutor) {
            return abstractAsyncExecutor.getConfiguration().getMaxJobAge();
        }
        return null;
    }

    protected void lockJob(JobInfoEntity job, int lockTimeInMillis, JobServiceConfiguration jobServiceConfiguration) {
        GregorianCalendar gregorianCalendar = calculateLockExpirationTime(lockTimeInMillis, jobServiceConfiguration);
        job.setLockOwner(asyncExecutor.getLockOwner());
        job.setLockExpirationTime(gregorianCalendar.getTime());
    }

    protected GregorianCalendar calculateLockExpirationTime(int lockTimeInMillis, JobServiceConfiguration jobServiceConfiguration) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTime(jobServiceConfiguration.getClock().getCurrentTime());
        gregorianCalendar.add(Calendar.MILLISECOND, lockTimeInMillis);
        return gregorianCalendar;
    }
}
