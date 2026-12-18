package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.AdditionalInfoHistoryModel;

@Repository
public interface AdditionalInforHistoryRepository extends JpaRepository<AdditionalInfoHistoryModel, Long> {

	List<AdditionalInfoHistoryModel> findByUseridAndStartupidAndActive(long userid, long startupid, boolean active);

	AdditionalInfoHistoryModel findByIdAndActive(long id, boolean active);

	Page<AdditionalInfoHistoryModel> findByUseridAndStartupidAndActiveAndStatus(long userid, long id, boolean active,
			int status, Pageable paging);

	Page<AdditionalInfoHistoryModel> findByUseridInAndStartupidAndActiveAndStatus(List<Long> userid, long id,
			boolean active, int status, Pageable paging);

	List<AdditionalInfoHistoryModel> findByStatusAndUseridInAndStartupidAndActive(int status, List<Long> userid,
			long id, boolean active);

	List<AdditionalInfoHistoryModel> findByStatusAndUseridAndStartupidAndActive(int status, long userid, long id,
			boolean active);

}
