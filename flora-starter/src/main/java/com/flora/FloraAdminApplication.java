package com.flora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Flora Admin 启动类
 */
@SpringBootApplication
@EnableScheduling
public class FloraAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(FloraAdminApplication.class, args);
    }
}
