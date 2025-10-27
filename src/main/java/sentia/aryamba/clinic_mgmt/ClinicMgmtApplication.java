package sentia.aryamba.clinic_mgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableTransactionManagement
@SpringBootApplication
public class ClinicMgmtApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicMgmtApplication.class, args);
	}

}
