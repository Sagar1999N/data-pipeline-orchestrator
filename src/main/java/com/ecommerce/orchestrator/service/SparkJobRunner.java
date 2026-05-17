package com.ecommerce.orchestrator.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.springframework.stereotype.Service;

@Service
public class SparkJobRunner {

	private static final String SPARK_HOME = System.getenv("SPARK_HOME");
//	private static final String SPARK_JOB_JAR = "C:\\Code_Base_P\\brazilian\\brazilian-ecommerce-analytics\\target\\brazilian-ecommerce-analytics-1.0.0.jar";// /home/ubuntu/spark-jobs.jar"; // ← UPDATE PATH
	private static final String SPARK_JOB_JAR = "C:\\Code_Base_P\\BDPETE\\brazilian-ecommerce-analytics\\target\\brazilian-ecommerce-analytics-1.0.0.jar";
	static {
		if (SPARK_HOME == null) {
			throw new IllegalStateException("SPARK_HOME environment variable not set");
		}
	}

	public long runRefBronze(String date) throws Exception {
		return runJob("com.ecommerce.jobs.ReferenceDataIngestionJob", date);
	}

	public long runRefSilver(String date) throws Exception {
		return runJob("com.ecommerce.jobs.ReferenceSilverTransformationJob", date);
	}

	public long runBronze(String date) throws Exception {
		return runJob("com.ecommerce.jobs.DataIngestionJob", date);
	}

	public long runSilver(String date) throws Exception {
		return runJob("com.ecommerce.jobs.SilverTransformationJob", date);
	}

	public long runGold(String date) throws Exception {
		return runJob("com.ecommerce.jobs.GoldTransformationJob", date);
	}

	private long runJob(String className, String date) throws Exception {
		ProcessBuilder pb = new ProcessBuilder(SPARK_HOME + "\\bin\\spark-submit.cmd", "--class", className, "--master",
				"local[*]", SPARK_JOB_JAR, "--date", date);

		pb.redirectErrorStream(true);
		Process process = pb.start();

		long count = 0;
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.contains("OUTPUT_COUNT=")) {
					count = Long.parseLong(line.split("=")[1]);
				}
			}
		}

		int exitCode = process.waitFor();
		if (exitCode != 0) {
			throw new RuntimeException("Spark job failed with exit code " + exitCode);
		}

		return count;
	}
}