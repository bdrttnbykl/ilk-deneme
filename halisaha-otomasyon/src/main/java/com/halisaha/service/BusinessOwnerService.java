package com.halisaha.service;

import com.halisaha.model.BusinessOwner;
import com.halisaha.repository.BusinessOwnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

import java.util.Optional;

@Service
public class BusinessOwnerService {

    @Autowired
    private BusinessOwnerRepository businessOwnerRepository;

    public Optional<BusinessOwner> findById(Long id) {
        return businessOwnerRepository.findById(id);
    }

    public BusinessOwner saveBusinessOwner(BusinessOwner owner) {
        return businessOwnerRepository.save(owner);
    }

    public void deleteBusinessOwner(Long id) {
        businessOwnerRepository.deleteById(id);
    }

    public Optional<BusinessOwner> findByEmail(String email) {
        return businessOwnerRepository.findByEmail(email);
    }
    
    public List<BusinessOwner> getAll() {
        return businessOwnerRepository.findAll();
    }

}
