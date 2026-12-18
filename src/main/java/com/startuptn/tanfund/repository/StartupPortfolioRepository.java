package com.startuptn.tanfund.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPortfolioModel;

@Repository
public interface StartupPortfolioRepository extends JpaRepository<StartupPortfolioModel, Long> {

	StartupPortfolioModel findByIdAndActive(long startupPortfolioId, boolean active);

	List<StartupPortfolioModel> findByStartupidAndActive(long startupId, boolean active);

	@Query(value = "select submitteddate  from startupportfolio where active =:active and startupid =:startupId and submitteddate "
			+ "IS NOT NULL AND submitteddate <> '' and submit =:active ORDER BY id desc LIMIT 1", nativeQuery = true)
	String getLastSubmittedDateUsingStartupId(boolean active, long startupId);

	@Query(value = "select revenue, totalexpenses, cashbalance, monthlyburnrate, netincome, totalheadcount, mrr, arr, ebtida from startupportfolio  "
			+ "where active =:active and startupid =:startupId and month =:currentMonth and year =:currentYear and submit =:active", nativeQuery = true)
	List<Object[]> getCurrentYearDataUsingStartupIdUsingMonth(boolean active, long startupId, String currentMonth,
			int currentYear);

	@Query(value = "select sum(revenue) as revenue, sum(totalexpenses) as totalexpenses, sum(cashbalance) as cashbalance, "
			+ "sum(monthlyburnrate) as monthlyburnrate, sum(netincome) as netincome, sum(totalheadcount) as totalheadcount, "
			+ "sum(mrr) as mrr, sum(arr) as arr, sum(ebtida) as ebtida from startupportfolio where active =:active and "
			+ "startupid =:startupId and year =:currentYear and submit =:active", nativeQuery = true)
	List<Object[]> getCurrentYearDataUsingStartupIdUsingYear(boolean active, long startupId, int currentYear);

	@Query(value = "select sum(revenue) as revenue, sum(totalexpenses) as totalexpenses, sum(cashbalance) as cashbalance, "
			+ "sum(monthlyburnrate) as monthlyburnrate, sum(netincome) as netincome, sum(totalheadcount) as totalheadcount, "
			+ "sum(mrr) as mrr, sum(arr) as arr, sum(ebtida) as ebtida from startupportfolio where active =:active and "
			+ "startupid =:startupId and submit =:active and createdtimestamp BETWEEN :startDate AND :endDate", nativeQuery = true)
	List<Object[]> getDataUsingStartupIdAndStarDateAndEndDate(boolean active, long startupId, LocalDate startDate,
			LocalDate endDate);

	@Query(value = "select (select submitteddate from startupportfolio where active =:active and startupid =:startupId and "
			+ "submit =:active order by id desc limit 1) as submitteddate, sum(sp2.totalcustomers) + sum(sp2.newcustomers) "
			+ "as total_customers, sum(sp1.newcustomers) as newcustomers, sum(sp1.activecustomers) as activecustomers, "
			+ "sum(sp1.cac) as cac, sum(sp1.churnedcustomers) as churnedcustomers, sum(sp2.totalorders) + sum(sp1.orders) "
			+ "AS total_orders, sum(sp2.totalrevenue) + sum(sp1.revenue) AS total_revenue, sum(sp1.revenue) AS revenue "
			+ "from startupportfolio sp1, startupportfolio sp2 where sp1.active =:active and sp1.submit =:active and "
			+ "sp1.startupid =:startupId and sp1.createdtimestamp BETWEEN :startDate AND :endDate and sp2.active =:active "
			+ "and sp2.submit =:active and sp2.startupid =:startupId ", nativeQuery = true)
	List<Object[]> getDataUsingStartupIdAndStarDateAndEndDateForPerformanceDash(boolean active, long startupId,
			LocalDate startDate, LocalDate endDate);

	@Query(value = "select (select submitteddate from startupportfolio where active =:active and startupid =:startupId and "
			+ "submit =:active order by id desc limit 1) as submitteddate, sum(sp2.totalcustomers) + sum(sp2.newcustomers) "
			+ "as total_customers, sum(sp1.newcustomers) as newcustomers, sum(sp1.activecustomers) as activecustomers, "
			+ "sum(sp1.cac) as cac, sum(sp1.churnedcustomers) as churnedcustomers, sum(sp2.totalorders) + sum(sp1.orders) "
			+ "AS total_orders, sum(sp2.totalrevenue) + sum(sp1.revenue) AS total_revenue , sum(sp1.revenue) AS revenue "
			+ "from startupportfolio sp1, startupportfolio sp2 where sp1.active =:active and sp1.submit =:active and "
			+ "sp1.startupid =:startupId and sp1.year =:currentYear and sp2.active =:active and sp2.submit =:active and sp2.startupid =:startupId", nativeQuery = true)
	List<Object[]> getCurrentYearDataUsingStartupIdUsingYearForPerformanceDash(boolean active, long startupId,
			int currentYear);

	@Query(value = "select  sp1.submitteddate, sum(sp2.totalcustomers) + sum(sp2.newcustomers) as total_customers, sp1.newcustomers, "
			+ "sp1.activecustomers, sp1.cac, sp1.churnedcustomers, sum(sp2.totalorders) + sum(sp1.orders) AS total_orders, "
			+ "sum(sp2.totalrevenue) + sum(sp1.revenue) AS total_revenue, sp1.revenue from startupportfolio sp1, startupportfolio sp2 "
			+ "where sp1.active =:active and sp1.submit =:active and sp1.startupid =:startupId and sp1.month =:currentMonth and "
			+ "sp1.year =:currentYear and sp2.active =:active and sp2.submit =:active and sp2.startupid =:startupId "
			+ "group by sp1.submitteddate, sp1.newcustomers, sp1.activecustomers, sp1.cac, sp1.churnedcustomers, sp1.revenue", nativeQuery = true)
	List<Object[]> getCurrentYearDataUsingStartupIdUsingMonthForPerformanceDash(boolean active, long startupId,
			String currentMonth, int currentYear);

	StartupPortfolioModel findByStartupidAndActiveAndMonth(long startupId, boolean active, String currentMonth);

	StartupPortfolioModel findByStartupidAndActiveAndYear(long startupId, boolean active, int previousYear);

	@Query(value = "SELECT am.month, COALESCE(sp.revenue, 0) AS revenue FROM (SELECT unnest(ARRAY['January', 'February', "
			+ "'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'])AS month) am "
			+ "LEFT JOIN (SELECT to_char(to_date(month, 'Month'), 'FMMonth') AS month, revenue FROM startupportfolio WHERE active =:active "
			+ "AND submit =:active and startupid =:startupId and year =:year) sp ON am.month = sp.month ORDER BY to_date(am.month, 'Month')", nativeQuery = true)
	List<Object[]> getYearlyRevenueReports(boolean active, long startupId, int year);

	@Query(value = "SELECT am.month, COALESCE(sp.revenue, 0), COALESCE(sp.orders, 0) AS acl FROM "
			+ "(SELECT unnest(ARRAY['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', "
			+ "'November', 'December'])AS month) am LEFT JOIN (SELECT to_char(to_date(month, 'Month'), 'FMMonth') AS month,  "
			+ "revenue, orders FROM startupportfolio WHERE active =:active  AND submit =:active and  "
			+ "year =:year and startupid =:startupId) sp ON am.month = sp.month ORDER BY to_date(am.month, 'Month')", nativeQuery = true)
	List<Object[]> getYearlyAverageOrderReports(boolean active, long startupId, int year);

	@Query(value = "SELECT am.month, COALESCE(sp.averagecustomerlifetime, 0), COALESCE(sp.averagelifetimevalue, 0) AS acl FROM "
			+ "(SELECT unnest(ARRAY['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', "
			+ "'November', 'December'])AS month) am LEFT JOIN (SELECT to_char(to_date(month, 'Month'), 'FMMonth') AS month,  "
			+ "averagecustomerlifetime, averagelifetimevalue FROM startupportfolio WHERE active =:active  AND submit =:active and  "
			+ "year =:year and startupid =:startupId) sp ON am.month = sp.month ORDER BY to_date(am.month, 'Month')", nativeQuery = true)
	List<Object[]> getYearlyCustomerLifeTimeReport(boolean active, long startupId, int year);
}
