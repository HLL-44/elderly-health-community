package com.example.service;

import com.example.dto.HealthReportGenerationResult;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class HealthReportJobManager {

    private final Map<String, JobStatus> jobs = new ConcurrentHashMap<>();

    public String createJob(Integer userId) {
        String jobId = UUID.randomUUID().toString();
        JobStatus status = new JobStatus();
        status.setJobId(jobId);
        status.setUserId(userId);
        status.setState(JobState.PENDING);
        status.setMessage("任务已创建，正在等待执行");
        status.setLastUpdated(Date.from(Instant.now()));
        jobs.put(jobId, status);
        return jobId;
    }

    public void markRunning(String jobId) {
        update(jobId, status -> {
            status.setState(JobState.RUNNING);
            status.setMessage("任务执行中");
        });
    }

    public void markSuccess(String jobId, HealthReportGenerationResult result) {
        update(jobId, status -> {
            status.setState(JobState.SUCCESS);
            status.setMessage(result.getMessage());
            status.setResult(result);
        });
    }

    public void markFailed(String jobId, String errorMsg) {
        update(jobId, status -> {
            status.setState(JobState.FAILED);
            status.setMessage(errorMsg);
        });
    }

    public Optional<JobStatus> getStatus(String jobId) {
        return Optional.ofNullable(jobs.get(jobId));
    }

    private void update(String jobId, java.util.function.Consumer<JobStatus> consumer) {
        JobStatus status = jobs.get(jobId);
        if (status == null) {
            return;
        }
        consumer.accept(status);
        status.setLastUpdated(Date.from(Instant.now()));
    }

    public enum JobState {
        PENDING, RUNNING, SUCCESS, FAILED
    }

    public static class JobStatus {
        private String jobId;
        private Integer userId;
        private JobState state;
        private String message;
        private Date lastUpdated;
        private HealthReportGenerationResult result;

        public String getJobId() {
            return jobId;
        }

        public void setJobId(String jobId) {
            this.jobId = jobId;
        }

        public Integer getUserId() {
            return userId;
        }

        public void setUserId(Integer userId) {
            this.userId = userId;
        }

        public JobState getState() {
            return state;
        }

        public void setState(JobState state) {
            this.state = state;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Date getLastUpdated() {
            return lastUpdated;
        }

        public void setLastUpdated(Date lastUpdated) {
            this.lastUpdated = lastUpdated;
        }

        public HealthReportGenerationResult getResult() {
            return result;
        }

        public void setResult(HealthReportGenerationResult result) {
            this.result = result;
        }
    }
}

