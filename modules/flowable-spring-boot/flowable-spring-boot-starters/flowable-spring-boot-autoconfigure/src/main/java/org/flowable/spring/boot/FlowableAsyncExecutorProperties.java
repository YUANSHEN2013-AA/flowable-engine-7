package org.flowable.spring.boot;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "flowable.async-executor")
public class FlowableAsyncExecutorProperties {

    private Duration maxJobAge;

    public Duration getMaxJobAge() {
        return maxJobAge;
    }

    public void setMaxJobAge(Duration maxJobAge) {
        this.maxJobAge = maxJobAge;
    }
}
