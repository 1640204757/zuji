package com.zuji.zuji;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.freemarker.FreeMarkerAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;


@EnableAsync
@SpringBootApplication(exclude = { FreeMarkerAutoConfiguration.class})
public class ZujiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZujiBackendApplication.class, args);
    }

}
