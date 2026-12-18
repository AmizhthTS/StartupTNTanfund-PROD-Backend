package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialActivityModel;

@Repository
public interface StartupCustomerTestimonialActivityRepository
		extends JpaRepository<StartupCustomerTestimonialActivityModel, Long> {

}
