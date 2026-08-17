package com.ex2;

import com.ex2.incident.IncidentExtraction;
import com.ex2.incident.IncidentReport;
import com.ex2.incident.IncidentReportMapper;
import com.ex2.incident.IncidentReportRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Ex2Application {

    private static final Logger LOGGER = LoggerFactory.getLogger(Ex2Application.class);

    public static void main(String[] args) {
        SpringApplication.run(Ex2Application.class, args);
    }

    @Bean
    CommandLineRunner demonstrateDefensiveMapping(IncidentReportRepository repository) {
        return arguments -> {
            IncidentExtraction extraction = new IncidentExtraction(
                    "Xe DRV-1024 va cham nhe tai Quan 1 luc 08:30.",
                    "DRV-1024", "accident", "Va cham nhe, khong co thuong vong.",
                    Instant.parse("2026-08-17T01:30:00Z"), "Quan 1, TP.HCM", new BigDecimal("0.94"));

            IncidentReport savedReport = repository.save(IncidentReportMapper.toEntity(extraction));
            LOGGER.info("IncidentExtraction created: driverId={}, confidence={}",
                    extraction.driverId(), extraction.confidence());
            LOGGER.info("IncidentReport persisted: id={}, type={}",
                    savedReport.getId(), savedReport.getIncidentType());
        };
    }

}
