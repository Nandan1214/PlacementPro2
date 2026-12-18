package com.placementpro.service;

import com.placementpro.dto.CompanyRequest;
import com.placementpro.entity.Company;
import com.placementpro.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Company getCompany(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Company not found"));
    }

    public Company addCompany(CompanyRequest request) {

        Company company = new Company();

        mapCompany(company, request);

        return companyRepository.save(company);
    }

    public Company updateCompany(Long id,
                                 CompanyRequest request) {

        Company company = getCompany(id);

        mapCompany(company, request);

        return companyRepository.save(company);
    }

    public void deleteCompany(Long id) {
        Company company = getCompany(id);
        companyRepository.delete(company);
    }

    public List<Company> searchCompanies(String name) {
        return companyRepository
                .findByNameContainingIgnoreCase(name);
    }

    public long countCompanies() {
        return companyRepository.count();
    }

    private void mapCompany(Company company,
                            CompanyRequest request) {

        LocalDate.parse(request.deadline());

        company.setName(request.name());
        company.setJob(request.job());
        company.setCgpa(request.cgpa());
        company.setBranch(request.branch());
        company.setBacklogs(request.backlogs());
        company.setDeadline(request.deadline());
        company.setPackageText(request.packageText());
    }
}