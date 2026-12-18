package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.LddConfigModel;

@Repository
public interface LddConfigRepository extends JpaRepository<LddConfigModel, Long> {

	List<LddConfigModel> findByActiveAndTitleAndRound(boolean active, String title, String round);

	List<LddConfigModel> findByActiveAndRound(boolean active, String round);

	LddConfigModel findByIdAndActive(long id, boolean active);

	List<LddConfigModel> findByActiveAndRoundAndTitleNotContains(boolean b, String string, String string2);

	List<LddConfigModel> findByActiveAndTitleAndRoundAndEntitytype(boolean b, String string, String round,
			String string2);

	List<LddConfigModel> findByActiveAndRoundAndEntitytypeAndTitleNotContains(boolean b, String string, String string2,
			String string3);


}