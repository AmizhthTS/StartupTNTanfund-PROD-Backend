package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPortfolioMetricsModel;

@Repository
public interface StartupPortfolioMetricsRepository extends JpaRepository<StartupPortfolioMetricsModel, Long> {

	StartupPortfolioMetricsModel findByIdAndActive(long id, boolean active);

	List<StartupPortfolioMetricsModel> findByStartupportfolioidAndActive(long id, boolean active);

}
