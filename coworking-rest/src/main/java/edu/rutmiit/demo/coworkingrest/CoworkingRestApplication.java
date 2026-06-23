package edu.rutmiit.demo.coworkingrest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.hateoas.config.EnableHypermediaSupport;

@SpringBootApplication(
        scanBasePackages = {
                "edu.rutmiit.demo.coworkingrest",
                "edu.rutmiit.demo.coworkingapicontract",
                "edu.rutmiit.demo.coworkingevents"
        },
        exclude = {DataSourceAutoConfiguration.class}
)
@EnableHypermediaSupport(type = EnableHypermediaSupport.HypermediaType.HAL)
public class CoworkingRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoworkingRestApplication.class, args);
    }
}
