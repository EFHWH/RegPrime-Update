package com.bayer.cp.agronomicprescription;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;

import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;

@SpringBootApplication
@ComponentScan({ "com.sap.cloud.sdk","com.bayer.cp.agronomicprescription","com.bayer.cp.agronomicprescription.configuration"})
@ServletComponentScan({ "com.sap.cloud.sdk","com.bayer.cp.agronomicprescription","com.bayer.cp.agronomicprescription.configuration"})
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
public class Application extends SpringBootServletInitializer
{
    @Override
    protected SpringApplicationBuilder configure( final SpringApplicationBuilder application )
    {
        return application.sources(Application.class);
    }

    public static void main( final String[] args )
    {
        SpringApplication.run(Application.class, args);
        
    }
}
