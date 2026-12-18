package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CpCsConfigModel;

@Repository
public interface CpCsConfigRepository extends JpaRepository<CpCsConfigModel, Long> {

	CpCsConfigModel findByActiveAndAttributeAndRound(boolean active, String attribute, String round);
	
	List<CpCsConfigModel> findByActiveAndRound(boolean active, String round);

}
