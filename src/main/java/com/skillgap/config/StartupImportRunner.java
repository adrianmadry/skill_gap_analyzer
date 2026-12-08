package com.skillgap.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.skillgap.dao.JobOfferRepository;
import com.skillgap.service.JobOfferImportService;

import lombok.extern.slf4j.Slf4j;

@Component 
@ConditionalOnProperty(
    value = "app.import.startup",
    havingValue = "true",
    matchIfMissing = false
)
@Slf4j
public class StartupImportRunner implements ApplicationRunner {

	private final JobOfferImportService importService;
	private final JobOfferRepository jobOfferRepository;

    public StartupImportRunner(JobOfferImportService importService, JobOfferRepository jobOfferRepository) {
        this.importService = importService;
        this.jobOfferRepository = jobOfferRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        
		if (jobOfferRepository.count() == 0) {
			log.info("Application ready - fetching offers...");
			try {

				importService.importAll();
				
			} catch (Exception e) {
				log.error("Error during offers fetching: ", e);
			}
		}
    }    
}
