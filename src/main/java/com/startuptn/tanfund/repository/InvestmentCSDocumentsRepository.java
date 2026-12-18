package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.InvestmentCSDocumentsModel;

@Repository
public interface InvestmentCSDocumentsRepository extends JpaRepository<InvestmentCSDocumentsModel, Long> {

	InvestmentCSDocumentsModel findByIdAndActive(long id, boolean active);

	InvestmentCSDocumentsModel findByStartupidAndActive(long startupId, boolean active);

}
