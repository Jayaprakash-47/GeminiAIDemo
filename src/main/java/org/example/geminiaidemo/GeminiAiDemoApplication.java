package org.example.geminiaidemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class GeminiAiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(GeminiAiDemoApplication.class, args);
    }

}
