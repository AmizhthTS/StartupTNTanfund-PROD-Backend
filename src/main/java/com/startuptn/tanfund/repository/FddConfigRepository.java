package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.FddConfigModel;

@Repository
public interface FddConfigRepository extends JpaRepository<FddConfigModel, Long> {

	List<FddConfigModel> findByActiveAndTitleAndRound(boolean active, String title, String round);

	List<FddConfigModel> findByActiveAndRound(boolean active, String round);

	FddConfigModel findByIdAndActive(long id, boolean active);

	@Query(value = "SELECT * FROM fddconfig  WHERE fddconfig.active = :active AND fddconfig.round = :round "
	        + "AND (fddconfig.title LIKE '%prioritydocuments%' "
	        + "OR fddconfig.title LIKE '%fddsection1%' "
	        + "OR fddconfig.title LIKE '%fddsection2%' "
	        + "OR fddconfig.title LIKE '%fddsection3%')", nativeQuery = true)
	List<FddConfigModel> findByActiveAndRoundAndTitleNotStartingWithPriorDigitsNative(boolean active, String round);


}