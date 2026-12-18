package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.BddConfigModel;

@Repository
public interface BddConfigRepository extends JpaRepository<BddConfigModel, Long> {

	List<BddConfigModel> findByActiveAndTitleAndRound(boolean active, String title, String round);

	List<BddConfigModel> findByActiveAndRound(boolean active, String round);

	BddConfigModel findByIdAndActive(long id, boolean active);

	List<BddConfigModel> findByActiveAndRoundAndTitleNotContains(boolean b, String string, String string2);
}