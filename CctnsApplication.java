
package com.cctns;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CctnsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CctnsApplication.class, args);
    }
}
