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
package org.flowable.spring.boot.asyncexecutor;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Flowable async executor.
 *
 * @author Flowable
 */
@ConfigurationProperties(prefix = "flowable.async-executor")
public class FlowableAsyncExecutorProperties {

    /**
     * The maximum age of a job before it is considered expired.
     * Jobs older than this duration will be marked as expired and will not be executed.
     * Default is 24 hours.
     */
    private Duration maxJobAge = Duration.ofHours(24);

    public Duration getMaxJobAge() {
        return maxJobAge;
    }

    public void setMaxJobAge(Duration maxJobAge) {
        this.maxJobAge = maxJobAge;
    }
}
