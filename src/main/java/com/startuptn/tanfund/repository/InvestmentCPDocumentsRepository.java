package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.InvestmentCPDocumentsModel;

@Repository
public interface InvestmentCPDocumentsRepository extends JpaRepository<InvestmentCPDocumentsModel, Long> {

	InvestmentCPDocumentsModel findByIdAndActive(long id, boolean active);

	InvestmentCPDocumentsModel findByStartupidAndActive(long startupId, boolean active);

}
