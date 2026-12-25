package com.foodbridge.provider.repository;

import com.foodbridge.provider.entity.Donation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByStatusAndExpiryDateGreaterThanEqualOrderByExpiryDate(String status, LocalDate date);
}
