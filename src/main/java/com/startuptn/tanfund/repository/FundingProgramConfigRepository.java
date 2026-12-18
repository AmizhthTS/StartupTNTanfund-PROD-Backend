package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.FundingProgramConfigModel;

@Repository
public interface FundingProgramConfigRepository extends JpaRepository<FundingProgramConfigModel, Integer> {

	FundingProgramConfigModel findByIdAndActive(long id, boolean b);

	List<FundingProgramConfigModel> findByPartnerInAndActive(List<String> partner, boolean b);

}