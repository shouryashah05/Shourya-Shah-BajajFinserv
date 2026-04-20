package com.healthrx.hiring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BajajFinservApplication {

    public static void main(String[] args) {
        SpringApplication.run(BajajFinservApplication.class, args);
        System.out.println("\n✓ App started. Ready to use.");
        System.out.println("  Inject HiringFlowRunner and call execute()");
        System.out.println("  Or use Postman to call the APIs directly.\n");
    }
}
