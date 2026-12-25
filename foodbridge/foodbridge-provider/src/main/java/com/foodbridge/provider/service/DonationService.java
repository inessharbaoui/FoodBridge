package com.foodbridge.provider.service;

import com.foodbridge.provider.entity.Donation;
import com.foodbridge.provider.exception.BusinessException;
import com.foodbridge.provider.repository.DonationRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DonationService {
    private final DonationRepository repository;

    public DonationService(DonationRepository repository) {
        this.repository = repository;
    }

    public Donation publish(String donor, String food, String category, double kg,
                            String expiry, String address) {
        require(donor, food, category, address);
        if (!(kg > 0)) throw new BusinessException("quantityKg must be greater than 0");
        LocalDate date = parse(expiry);
        if (date.isBefore(LocalDate.now())) throw new BusinessException("The food is already expired");
        return repository.save(new Donation(donor, food, category, kg, date, address));
    }

    public List<Donation> available() {
        return repository.findByStatusAndExpiryDateGreaterThanEqualOrderByExpiryDate("AVAILABLE", LocalDate.now());
    }

    public Donation reserve(long id, String charity) {
        require(charity);
        Donation donation = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Donation not found: " + id));
        if (!donation.getStatus().equals("AVAILABLE") || donation.getExpiryDate().isBefore(LocalDate.now()))
            throw new BusinessException("Donation is not available");
        donation.reserve(charity);
        return donation;
    }

    private void require(String... values) {
        for (String value : values)
            if (value == null || value.isBlank()) throw new BusinessException("A required field is empty");
    }

    private LocalDate parse(String value) {
        try {
            return LocalDate.parse(value == null ? "" : value);
        } catch (DateTimeParseException e) {
            throw new BusinessException("expiryDate must use the format YYYY-MM-DD");
        }
    }
}
