package com.olh.vocablearning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VocabLearningAppBeApplication {

  public static void main(String[] args) {
    SpringApplication.run(VocabLearningAppBeApplication.class, args);
  }

}
