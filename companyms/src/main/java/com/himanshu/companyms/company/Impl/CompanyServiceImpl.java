package com.himanshu.companyms.company.Impl;

import com.himanshu.companyms.company.Company;
import com.himanshu.companyms.company.CompanyRepository;
import com.himanshu.companyms.company.CompanyService;
import com.himanshu.companyms.company.client.ReviewClient;
import com.himanshu.companyms.company.dto.ReviewMessage;
import jakarta.ws.rs.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;
    private final ReviewClient reviewClient;
    public CompanyServiceImpl(CompanyRepository companyRepository,ReviewClient reviewClient) {
        this.companyRepository = companyRepository;
        this.reviewClient=reviewClient;
    }
    @Override
    public List<Company> getAllCompany() {
        return companyRepository.findAll();
    }
    @Override
    public boolean updateCompany(Long id, Company company) {
        Optional<Company> companyOptional=companyRepository.findById(id);
        if(companyOptional.isPresent()){
            Company companyToUpdate= companyOptional.get();
            companyToUpdate.setDescription(company.getDescription());
            companyToUpdate.setName(company.getName());
            companyRepository.save(companyToUpdate);
            return true;
        }
        else {
            return false;
        }
    }
    @Override
    public void createCompany(Company company) {
        companyRepository.save(company);
    }
    @Override
    public boolean DeleteCompany(Long id) {
        if(companyRepository.existsById(id)) {
            companyRepository.deleteById(id);
            return true;
        }
        else {
            return false;
        }
    }
    @Override
    public Company getCompanyById(Long id) {
        return  companyRepository.findById(id).orElse(null);
    }

    @Override
    public void updateCompanyRating(ReviewMessage reviewMessage) {
        System.out.println(reviewMessage.getDescription());
        Company company=companyRepository.findById(reviewMessage.getCompanyId())
                .orElseThrow(()-> new NotFoundException("company Not found  "+ reviewMessage.getCompanyId()));

        double averageRating=reviewClient.getAverageRatingForCompany(reviewMessage.getCompanyId());
        company.setRating(averageRating);
        companyRepository.save(company);
    }

}
