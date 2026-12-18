package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.UserOtpModel;

@Repository
public interface UserOtpRepository extends JpaRepository<UserOtpModel, Long> {
	
	UserOtpModel findByOtpAndActiveAndStatus(String otp, boolean active, String status);
	
	List<UserOtpModel> findByUseridAndActiveAndStatus(long id, boolean active, String status);

}