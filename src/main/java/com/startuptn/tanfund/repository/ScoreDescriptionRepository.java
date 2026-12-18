package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ScoreDescriptionModel;

@Repository
public interface ScoreDescriptionRepository extends JpaRepository<ScoreDescriptionModel, Long> {

	List<ScoreDescriptionModel> findByActiveAndPanelroundquestionsidOrderByRatingAsc(boolean active, long panelroundquestionsid);
	
	ScoreDescriptionModel findByActiveAndPanelroundquestionsidAndRatingOrderByRatingAsc(boolean active, long panelroundquestionsid, int rating);

}
