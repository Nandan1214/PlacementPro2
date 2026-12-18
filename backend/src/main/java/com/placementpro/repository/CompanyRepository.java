package com.placementpro.repository;

import com.placementpro.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CompanyRepository
        extends JpaRepository<Company, Long> {

    List<Company> findByNameContainingIgnoreCase(String name);

    List<Company> findByBranchIgnoreCase(String branch);

    List<Company> findByCgpaLessThanEqual(double cgpa);
}