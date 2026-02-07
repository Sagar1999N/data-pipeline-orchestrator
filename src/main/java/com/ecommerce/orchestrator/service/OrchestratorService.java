package com.ecommerce.orchestrator.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.orchestrator.model.ProcessingLog;
import com.ecommerce.orchestrator.repository.ProcessingLogRepository;
import com.ecommerce.orchestrator.util.DateRangeUtil;

@Service
public class OrchestratorService {

	@Autowired
	private ProcessingLogRepository logRepo;

	@Autowired
	private SparkJobRunner sparkRunner;

	private static final int MAX_RETRIES = 3;

	public void runBackfill() throws Exception {
		ensureReferenceDataProcessed();
		logRepo.createTableIfNotExists();
		List<String> dates = DateRangeUtil.getAllDates();

		for (String date : dates) {
			processDate(date);
		}
	}

	private static final String REF_MARKER_FILE = "data/ref_data_processed.flag";

	// 👇 CHECK IF REFERENCE DATA ALREADY PROCESSED
	private boolean referenceDataExists() {
		return Files.exists(Paths.get(REF_MARKER_FILE));
	}

	private void ensureReferenceDataProcessed() {
		if (!referenceDataExists()) {
			System.out.println("🔄 Processing reference data (one-time)...");
			try {
				sparkRunner.runRefBronze("2016-09-04"); // dummy date (not used in ref jobs)
				sparkRunner.runRefSilver("2016-09-04");
				markReferenceDataAsProcessed();
				System.out.println("✅ Reference data processing completed.");
			} catch (Exception e) {
				throw new RuntimeException("Reference data processing failed", e);
			}
		} else {
			System.out.println("⏭️  Reference data already processed — skipping.");
		}
	}

	private void markReferenceDataAsProcessed() {
		try {
			Path markerPath = Paths.get(REF_MARKER_FILE);
			// Create parent dir if missing
			Files.createDirectories(markerPath.getParent());
			// Create empty marker file
			Files.createFile(markerPath);
			System.out.println("✅ Reference data marked as processed: " + REF_MARKER_FILE);
		} catch (IOException e) {
			throw new RuntimeException("Failed to create reference data marker file", e);
		}
	}

	private void processDate(String date) throws Exception {
		ProcessingLog log = logRepo.findByDate(date);
		if (log == null) {
			log = new ProcessingLog();
			log.setProcessingDate(date);
			log.setStatus("PENDING");
			log.setRetries(0);
		}

		if ("SUCCESS".equals(log.getStatus())) {
			System.out.println("Skipping already successful: " + date);
			return;
		}

		if (log.getRetries() >= MAX_RETRIES) {
			System.out.println("Skipping max-retry-failed: " + date);
			return;
		}

		boolean success = false;
		Exception lastError = null;
		for (int attempt = log.getRetries(); attempt < MAX_RETRIES && !success; attempt++) {
			try {
				// Update to RUNNING
				log.setStatus("RUNNING");
				log.setStartTime(Instant.now());
				log.setRetries(attempt);
				logRepo.saveOrUpdate(log);

				// Run pipeline
				long bronze = sparkRunner.runBronze(date);
				long silver = sparkRunner.runSilver(date);
				long gold = sparkRunner.runGold(date);

				// Mark success
				log.setStatus("SUCCESS");
				log.setEndTime(Instant.now());
				log.setBronzeCount(bronze);
				log.setSilverCount(silver);
				log.setGoldCount(gold);
				log.setErrorMessage(null);
				success = true;

			} catch (Exception e) {
				lastError = e;
				log.setErrorMessage(e.getMessage());
				log.setRetries(attempt + 1);
				System.out.println("Failed attempt " + (attempt + 1) + " for " + date + ": " + e.getMessage());
				try {
					Thread.sleep(3000);
				} catch (InterruptedException ie) {
				}
			}
			logRepo.saveOrUpdate(log);
		}

		if (!success) {
			log.setStatus("FAILED");
			log.setErrorMessage(lastError != null ? lastError.getMessage() : "Unknown error");
			logRepo.saveOrUpdate(log);
		}
	}
}