package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupFundRecievedModel;

@Repository
public interface StartupFundRecievedRepository extends JpaRepository<StartupFundRecievedModel, Long>, JpaSpecificationExecutor<StartupFundRecievedModel> {

	StartupFundRecievedModel findByStartupidAndFundingprogramversionconfigidAndActive(long id1, long id2, boolean b);

	Page<StartupFundRecievedModel> findByFundingprogramversionconfigidAndActive(long id1, boolean b, Pageable paging);

	Page<StartupFundRecievedModel> findByFundingprogramversionconfigidInAndActive(List<Long> id1, boolean b,
			Pageable paging);

	Page<StartupFundRecievedModel> findByActive(boolean b, Pageable paging);
}
