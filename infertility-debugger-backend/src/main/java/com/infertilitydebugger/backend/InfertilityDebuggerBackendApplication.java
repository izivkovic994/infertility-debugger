package com.infertilitydebugger.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class InfertilityDebuggerBackendApplication {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(InfertilityDebuggerBackendApplication.class);
		if (ManagedDesktopMode.isRequested(args)) {
			ManagedDesktopMode.enable(application);
		}
		application.run(args);
	}

}
