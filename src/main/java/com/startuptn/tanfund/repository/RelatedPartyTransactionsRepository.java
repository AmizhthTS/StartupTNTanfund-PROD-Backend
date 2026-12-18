package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.RelatedPartyTransactionsModel;

@Repository
public interface RelatedPartyTransactionsRepository extends JpaRepository<RelatedPartyTransactionsModel, Long> {

	RelatedPartyTransactionsModel findByIdAndActive(long id, boolean b);

	List<RelatedPartyTransactionsModel> findByStartupapplicationidAndActive(long id, boolean b);

}
