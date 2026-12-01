package com.dentalsoft;

import com.dentalsoft.config.CabinetProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CabinetProperties.class)
public class DentalSoftApplication {

    public static void main(String[] args) {
        SpringApplication.run(DentalSoftApplication.class, args);
    }

}
