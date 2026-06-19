package com.rebootchan;

import com.rebootchan.config.DatabaseUrlAdapter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RebootChanApplication {

    public static void main(String[] args) {
        DatabaseUrlAdapter.applyFromEnvironment(System.getenv());
        SpringApplication.run(RebootChanApplication.class, args);
    }
}
