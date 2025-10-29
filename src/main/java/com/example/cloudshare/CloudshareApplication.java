package com.example.cloudshare;

import com.example.cloudshare.security.Clerk_JwksProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CloudshareApplication {

	public static void main(String[] args) {
		ApplicationContext context=SpringApplication.run(CloudshareApplication.class, args);

	}

}
