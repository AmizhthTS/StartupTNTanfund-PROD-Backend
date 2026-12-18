package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.AnnualFilingsLast3YearsModel;

@Repository
public interface AnnualFilingsLast3YearsRepository extends JpaRepository<AnnualFilingsLast3YearsModel, Long> {

	AnnualFilingsLast3YearsModel findByIdAndActive(long id, boolean active);
	
	List<AnnualFilingsLast3YearsModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

}