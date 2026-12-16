package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CPAdditionalInfoHistoryModel;

@Repository
public interface CPAdditionalInforHistoryRepository extends JpaRepository<CPAdditionalInfoHistoryModel, Long> {

	CPAdditionalInfoHistoryModel findByIdAndActive(long id, boolean active);

	Page<CPAdditionalInfoHistoryModel> findByUseridAndStartupidAndActiveAndStatus(long userid, long id, boolean active,
			int status, Pageable paging);

	List<CPAdditionalInfoHistoryModel> findByStatusAndUseridAndStartupidAndActive(int status, long userid, long id,
			boolean active);

	Page<CPAdditionalInfoHistoryModel> findByStartupidAndActiveAndStatusAndType(long id, boolean b, int status,
			String type, Pageable paging);

	List<CPAdditionalInfoHistoryModel> findByStatusAndStartupidAndTypeAndActive(int i, long id, String type, boolean b);

	Page<CPAdditionalInfoHistoryModel> findByStartupidAndActiveAndStatusInAndType(long id, boolean b,
			List<Integer> statusList, String type, Pageable paging);
}
