package com.placementpro.config;

import com.placementpro.entity.User;
import com.placementpro.entity.Company;
import com.placementpro.repository.UserRepository;
import com.placementpro.repository.CompanyRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_PASSWORD:}") String adminPassword,
            @Value("${app.seed-demo-data:false}") boolean seedDemoData) {

        return args -> {

            if (!userRepository.existsById("admin")
                    && adminPassword.length() >= 12) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setPassword(
                        passwordEncoder.encode(adminPassword));

                admin.setRole("ADMIN");
                admin.setEmailVerified(true);

                userRepository.save(admin);
            }

            if (seedDemoData && companyRepository.count() == 0) {

                companyRepository.save(createCompany(
                        "Demo TCS",
                        "Software Engineer",
                        6.0, "Any", 0, "3.5 LPA"));

                companyRepository.save(createCompany(
                        "Demo Infosys",
                        "Systems Engineer",
                        6.5, "Any", 0, "4 LPA"));

                companyRepository.save(createCompany(
                        "Demo Tech Labs",
                        "Java Developer",
                        7.0, "CSE", 1, "6 LPA"));
            }
        };
    }

    private Company createCompany(
            String name,
            String job,
            double cgpa,
            String branch,
            int backlogs,
            String packageText) {

        Company company = new Company();

        company.setName(name);
        company.setJob(job);
        company.setCgpa(cgpa);
        company.setBranch(branch);
        company.setBacklogs(backlogs);
        company.setPackageText(packageText);
        company.setDeadline("2099-12-31");

        return company;
    }
}