package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CompanyMeetingsModel;

@Repository
public interface CompanyMeetingsRepository extends JpaRepository<CompanyMeetingsModel, Long> {

	CompanyMeetingsModel findByIdAndActive(long id, boolean active);
	
	List<CompanyMeetingsModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

	CompanyMeetingsModel findByIdAndTypeAndActive(long id, String string, boolean active);

	List<CompanyMeetingsModel> findByStartupapplicationidAndTypeAndActive(long startupAppId, String type, boolean active);

}
