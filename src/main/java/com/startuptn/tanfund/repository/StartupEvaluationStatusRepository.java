package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupEvaluationStatusModel;

@Repository
public interface StartupEvaluationStatusRepository extends JpaRepository<StartupEvaluationStatusModel, Long> {

	StartupEvaluationStatusModel findByStartupidAndActive(long id, boolean b);

	List<StartupEvaluationStatusModel> findByStartupidInAndActive(List<Long> ids, boolean a);
}