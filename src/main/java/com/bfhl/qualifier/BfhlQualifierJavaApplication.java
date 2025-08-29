package com.bfhl.qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({StudentProperties.class})
public class BfhlQualifierJavaApplication implements CommandLineRunner {
    private final QualifierService qualifierService;

    public BfhlQualifierJavaApplication(QualifierService qualifierService) {
        this.qualifierService = qualifierService;
    }

    public static void main(String[] args) {
        SpringApplication.run(BfhlQualifierJavaApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        qualifierService.execute();
    }
}
