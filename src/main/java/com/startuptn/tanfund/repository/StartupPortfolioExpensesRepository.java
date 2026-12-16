package com.startuptn.tanfund.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPortfolioExpensesModel;

@Repository
public interface StartupPortfolioExpensesRepository extends JpaRepository<StartupPortfolioExpensesModel, Long> {

	List<StartupPortfolioExpensesModel> findByStartupportfolioidAndActive(long portfolioId, boolean active);

	StartupPortfolioExpensesModel findByIdAndActive(long id, boolean active);

	@Query(value = "select sfe.key, sfe.value from startupportfolioexpenses sfe, startupportfolio sf where sf.id = sfe.startupportfolioid and sf.active =:active "
			+ "and sfe.active = true and sf.startupid =:startupId and sf.month =:month and sf.submit =:active order by sfe.key", nativeQuery = true)
	List<Object[]> getKeyAndValueUsingActiveAndStartupIdAndMonth(boolean active, long startupId, String month);

	@Query(value = "select sfe.key, sfe.value from startupportfolioexpenses sfe, startupportfolio sf where sf.id = sfe.startupportfolioid and sf.active =:active "
			+ "and sfe.active = true and sf.startupid =:startupId and sf.year =:year and sf.submit =:active order by sfe.key", nativeQuery = true)
	List<Object[]> getKeyAndValueUsingActiveAndStartupIdAndYear(boolean active, long startupId, int year);

	@Query(value = "select sfe.key, sfe.value from startupportfolioexpenses sfe, startupportfolio sf where sf.id = sfe.startupportfolioid and sf.active =:active "
			+ "and sfe.active = true and sf.startupid =:startupId and sf.submit =:active and sf.createdtimestamp BETWEEN :startDate AND :endDate order by sfe.key", nativeQuery = true)
	List<Object[]> getKeyAndValueUsingActiveAndStartupIdAndStartDateAndEndDate(boolean active, long startupId,
			LocalDate startDate, LocalDate endDate);

}
