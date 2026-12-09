package com.atn.demo.processor;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
//@Component
public class BatchScheduler {

	private JobOperator jobOperator;
    
    private Job importProductJob;
    
    public BatchScheduler(JobOperator jobOperator, Job job) {
		this.jobOperator = jobOperator;
		this.importProductJob = job;
	}

    //@Scheduled(cron = "0 0/2 * * * ?")
    public void runJob() throws Exception {
        JobParameters parameters = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();
        jobOperator.run(importProductJob, parameters);
    }
}
