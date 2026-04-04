package com.sky.learning.problem;

import com.sky.learning.problem.api.config.ProblemProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ProblemProperties.class)
public class ProblemApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProblemApiApplication.class, args);
    }

}
