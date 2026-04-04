package com.sky.problemapi;

import org.springframework.boot.SpringApplication;

public class TestProblemApiApplication {

    public static void main(String[] args) {
        SpringApplication.from(ProblemApiApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
