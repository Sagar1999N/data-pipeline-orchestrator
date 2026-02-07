package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import com.ecommerce.orchestrator.service.OrchestratorService;

@SpringBootApplication
public class OrchestratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrchestratorApplication.class, args);
    }

    // 👇 ADD THIS INNER CLASS
    @Component
    public static class StartupRunner implements CommandLineRunner {

        @Autowired
        private OrchestratorService orchestratorService;

        @Override
        public void run(String... args) throws Exception {
            System.out.println("🚀 Starting batch orchestration for 774 days...");
            orchestratorService.runBackfill();
            System.out.println("✅ Orchestration completed.");
        }
    }
}