package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPortfolioDocumentsModel;

@Repository
public interface StartupPortfolioDocumentsRepository extends JpaRepository<StartupPortfolioDocumentsModel, Long> {

	StartupPortfolioDocumentsModel findByIdAndActive(long startupPortfolioDocumentsId, boolean active);

	List<StartupPortfolioDocumentsModel> findByStartupportfolioidAndActive(long id, boolean active);

}
