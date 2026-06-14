package com.onushiddhanto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * onushiddhanto (অনুসিদ্ধান্ত) — application entry point.
 *
 * <p>A Bangla-language logical problem-solving platform for Bangladeshi
 * school and college students.</p>
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class OnushiddhantoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnushiddhantoApplication.class, args);
    }
}
