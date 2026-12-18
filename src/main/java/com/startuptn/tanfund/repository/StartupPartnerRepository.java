package com.startuptn.tanfund.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.startuptn.tanfund.entitymodel.StartupPartnerModel;

public interface StartupPartnerRepository
		extends JpaRepository<StartupPartnerModel, Integer>, JpaSpecificationExecutor<StartupPartnerModel> {

	List<StartupPartnerModel> findByStartupidAndActive(long startupId, boolean active);

	StartupPartnerModel findByStartupidAndRoundAndFundContainsAndActive(long startupId, int round, String fund,
			boolean active);

	List<StartupPartnerModel> findByPartnerorinvestoridAndActive(long id, boolean active);

	@Query(value = "SELECT startupid FROM startuppartner " + "WHERE active = :active "
			+ "AND partnerorinvestorid = :id "
			+ "AND LOWER(startupname) LIKE '%' || LOWER(:name) || '%'", nativeQuery = true)
	List<Long> getStartupidList(boolean active, long id, String name);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid = :id order by startupname", nativeQuery = true)
	List<Long> getStartupidList2(boolean active, long id);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid = :id and startupid in (:id2) order by startupname", nativeQuery = true)
	List<Long> getStartupidList3(boolean active, long id, List<Long> id2);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestoridAndRoundGreaterThan(boolean active, long id, int round,
			Pageable paging);

	List<StartupPartnerModel> findByActiveAndPartnerorinvestoridAndRoundGreaterThanAndStartupnameContainsIgnoreCaseAndIdIn(
			boolean active, long id, int round, String name, List<Long> idList);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestorid(boolean active, long id, Pageable paging);

	List<StartupPartnerModel> findByActiveOrderByStartupname(boolean active);

	StartupPartnerModel findByIdAndActive(long id, boolean active);

	StartupPartnerModel findByPartnerorinvestoridAndStartupidAndActive(long partnerid, long startupid, boolean active);

	Page<StartupPartnerModel> findByPartnerorinvestoridAndStartupidInAndActive(long partnerid, List<Long> startupid,
			boolean active, Pageable paging);

	List<StartupPartnerModel> findByActiveAndPartnerorinvestoridAndStartupidIn(boolean active, long partnerid,
			List<Long> startupid);

	Page<StartupPartnerModel> findByStartupidIn(List<Long> startupid, Pageable paging);

	Page<StartupPartnerModel> findByStartupidInAndFundContains(List<Long> startupid, String fund, Pageable paging);

	Page<StartupPartnerModel> findByStartupidInAndRoundAndFundContainsAndSelected(List<Long> startupid, int round,
			String fund, int selected, Pageable paging);

	List<StartupPartnerModel> findByActiveAndStartupidIn(boolean active, List<Long> startupid);

	List<StartupPartnerModel> findByActiveAndStartupid(boolean active, long startupid);

	Page<StartupPartnerModel> findByActiveAndStartupidAndPartnerorinvestoridIn(boolean active, long startupId,
			List<Long> idList, Pageable paging);

	@Query(value = "select * from startuppartner where active = :active and startupid = :startupid and LOWER(fund) like '%' || :fund || '%' order by id desc limit 1", nativeQuery = true)
	StartupPartnerModel getByActiveAndStartupidAndFundContains(boolean active, long startupid, String fund);

	@Query(value = "select distinct(startupid) from startuppartner where active = :active", nativeQuery = true)
	List<Long> getStartupidIdListByActive(@Param("active") boolean active);

	StartupPartnerModel findByPartnerorinvestoridAndStartupid(long partnerid, long startupid);

	List<StartupPartnerModel> findByActiveAndPartnerorinvestoridAndDistrictAndStartupidIn(boolean active, long id,
			String district, List<Long> id2);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestoridAndDistrictAndRoundGreaterThan(boolean active, long id,
			String district, int round, Pageable paging);

	// List<StartupPartnerModel>
	// findByActiveAndPartnerorinvestoridAndDistrictAndRoundGreaterThanAndStartupnameContainsIgnoreCaseAndIdIn(
	// boolean active, long id, String district, int round, String startupname,
	// List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and startupid in (:ids) and fund like '%' || :fund || '%' and lower(startupname) like '%' || :startupname || '%'", nativeQuery = true)
	List<Long> getStartupidByName(boolean active, String fund, String startupname, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and startupid in (:ids) and fund like '%' || :fund || '%'", nativeQuery = true)
	List<Long> getStartupidByFund(boolean active, String fund, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and startupid in (:ids) and fund like '%' || :fund || '%' and partnerorinvestorid = :id ", nativeQuery = true)
	List<Long> getStartupidByFundAndUserId(boolean active, String fund, List<Long> ids, long id);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid in (:id) "
			+ "and fund like '%' || :fund || '%' and startupid in (:ids)", nativeQuery = true)
	List<Long> getStartupidByDistrictAll(boolean active, List<Long> id, String fund, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid = :id "
			+ "and fund like '%' || :fund || '%' and startupid in (:ids)", nativeQuery = true)
	List<Long> getStartupidByDistrictAllV2(boolean active, long id, String fund, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active "
			+ "and district = :district and fund like '%' || :fund || '%' and startupid in (:ids)", nativeQuery = true)
	List<Long> getStartupidByDistrict(boolean active, String district, String fund, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active "
			+ "and district = :district and fund like '%' || :fund || '%' and startupid in (:ids) and partnerorinvestorid = :id ", nativeQuery = true)
	List<Long> getStartupidByDistrictAndHub(boolean active, String district, String fund, List<Long> ids, long id);

	@Query(value = "select startupid from startuppartner where active = :active "
			+ "and district = :district and startupid in (:ids)", nativeQuery = true)
	List<Long> getStartupidByDistrict(boolean active, String district, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active "
			+ "and fund like '%' || :fund || '%' and startupid in (:ids)", nativeQuery = true)
	List<Long> getStartupidByDistrictAllV3(boolean active, String fund, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid = :id "
			+ "and district = :district and fund like '%' || :fund || '%' and lower(startupname) like '%' || :startupname || '%' and id in (:ids)", nativeQuery = true)
	List<Long> getStartupidByFundAndDistrictAndName(boolean active, long id, String district, String fund,
			String startupname, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid in (:id) "
			+ "and district = :district and fund like '%' || :fund || '%' and id in (:ids)", nativeQuery = true)
	List<Long> getStartupidByFundAndDistrictAndNameV2(boolean active, List<Long> id, String district, String fund,
			List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid = :id "
			+ "and fund like '%' || :fund || '%' and lower(startupname) like '%' || :startupname || '%' and id in (:ids)", nativeQuery = true)
	List<Long> getStartupidByFundAndName(boolean active, long id, String fund, String startupname, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid in (:id) "
			+ "and fund like '%' || :fund || '%' and id in (:ids)", nativeQuery = true)
	List<Long> getStartupidByFundAndNameV2(boolean active, List<Long> id, String fund, List<Long> ids);

	@Query(value = "select startupid from startuppartner where active = :active and partnerorinvestorid in (:id) "
			+ "and district = :district and fund like '%' || :fund || '%' and id in (:ids)", nativeQuery = true)
	List<Long> getStartupidByFundAndDistrictAndNameV3(boolean active, List<Long> id, String district, String fund,
			List<Long> ids);

	@Query(value = "select startupid from startuppartner where round = :round and selected = :selected and startupid in (:ids)", nativeQuery = true)
	List<Long> getStartupidByRoundAndSelected(int round, int selected, List<Long> ids);

	@Query(value = "select distinct(startupid) from startuppartner where selected in (:selectedIds) and startupid in (:ids) and active = :active", nativeQuery = true)
	List<Long> getStartupidBySelectedIn(List<Integer> selectedIds, List<Long> ids, boolean active);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndDistrictAndFundContains(boolean active,
			List<Long> idList, String district, String fund, Pageable paging);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndFundContains(boolean active, List<Long> idList,
			String fund, Pageable paging);

	List<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndDistrictAndFundContainsAndStartupidIn(
			boolean active, List<Long> idList, String district, String fund, List<Long> id2);

	List<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndFundContainsAndStartupidIn(boolean active,
			List<Long> idList, String fund, List<Long> id2);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndDistrictAndStartupnameContainsIgnoreCaseAndFundContains(
			boolean active, List<Long> idList, String district, String startupname, String fund, Pageable paging);

	Page<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndStartupnameContainsIgnoreCaseAndFundContains(
			boolean active, List<Long> idList, String startupname, String fund, Pageable paging);

	@Query(value = "SELECT partnername FROM startuppartner WHERE startupid = :startupId and active = :active", nativeQuery = true)
	List<String> getPartnerNamesByStartupid(boolean active, long startupId);

	List<StartupPartnerModel> findByStartupid(@Param("startupId") long startupid);

	@Query(value = "select count(distinct(partnerorinvestorid)) from startuppartner where startupid in (:startupid) and active = :active", nativeQuery = true)
	Integer getInvestorCountByStartupId(List<Long> startupid, boolean active);

	@Query(value = "select count(distinct(startupid)) from startuppartner where startupid in (:startupid) and active = :active", nativeQuery = true)
	Integer getStartupCountByStartupId(List<Long> startupid, boolean active);

	// List<StartupPartnerModel>
	// findByActiveAndPartnerorinvestoridInAndDistrictAndStartupidInAndRoundGreaterThanAndIdIn(
	// boolean active, List<Long> id, String district, List<Long> startupid, int
	// round, List<Long> ids);

	List<StartupPartnerModel> findByActiveAndPartnerorinvestoridInAndStartupidInAndRoundGreaterThanAndIdIn(
			boolean active, List<Long> id, List<Long> startupid, int round, List<Long> ids);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndDistrictAndStartupnameContainsIgnoreCaseAndFundContainsAndActive(
			List<Long> idList, String district, String startupname, String fund, boolean active);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndDistrictAndFundContainsAndActive(List<Long> idList,
			String district, String fund, boolean active);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndStartupnameContainsIgnoreCaseAndFundContainsAndActive(
			List<Long> idList, String startupname, String fund, boolean active);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndFundContainsAndActive(List<Long> idList, String fund,
			boolean active);

	List<StartupPartnerModel> findByPartnerorinvestoridAndActiveAndRound(long id, boolean active, int round);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndStartupidInAndActiveAndRound(List<Long> idList,
			List<Long> idList2, boolean active, int round);

	@Query(value = "select id from startuppartner where active =:active and district in(:districtList) and startupid in (:startupids)", nativeQuery = true)
	List<Long> getIdByDistrict(boolean active, List<String> districtList, List<Long> startupids);

	StartupPartnerModel findByActiveAndStartupidAndPartnerorinvestorid(boolean active, Long startupsid,
			long panelroundid);

	StartupPartnerModel findByActiveAndStartupidAndFundContains(boolean active, Long startupsid, String fund);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndDistrictAndStartupnameContainsIgnoreCaseAndFundContainsAndActiveAndPartnername(
			List<Long> partnerIdList, String district, String searchString, String fund, boolean active, String hub);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndDistrictAndFundContainsAndActiveAndPartnername(
			List<Long> partnerIdList, String district, String fund, boolean active, String hub);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndStartupnameContainsIgnoreCaseAndFundContainsAndActiveAndPartnername(
			List<Long> partnerIdList, String searchString, String fund, boolean active, String hub);

	List<StartupPartnerModel> findByPartnerorinvestoridInAndFundContainsAndActiveAndPartnername(
			List<Long> partnerIdList, String fund, boolean active, String hub);

	@Query(value = "select count(*) from startuppartner where round = :round and selected =:status and id in (:idList);", nativeQuery = true)
	int getCountByStatusAndRound(int round, int status, List<Long> idList);

//	@Query(value = "select count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and round = :round and selected =:status "
//			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active "
//			+ "and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate));", nativeQuery = true)
//	int getCountByStatusAndRoundV2(String fund, boolean active, int round, int status, LocalDate startDate,
//			LocalDate endDate);

//	@Query(value = "select count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and round = :round "
//			+ "and selected =:status and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city = :city and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate));", nativeQuery = true)
//	int getCountByStatusAndRoundV3(String fund, boolean active, int round, int status, String city, LocalDate startDate,
//			LocalDate endDate);

//	@Query(value = "select count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and round = :round "
//			+ "and selected =:status and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city in"
//			+ "(select district from partnerhubmapping where active =:active and userid in "
//			+ "(select id from users where active =:active and name =:hub)))", nativeQuery = true)
//	int getCountByStatusAndRoundV11(String fund, boolean active, int round, int status, String hub);

//	@Query(value = "select count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and round = :round and selected =:status "
//			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active)", nativeQuery = true)
//	int getCountByStatusAndRoundV22(String fund, boolean active, int round, int status);

//	@Query(value = "select count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and round = :round "
//			+ "and selected =:status and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city = :city)", nativeQuery = true)
//	int getCountByStatusAndRoundV33(String fund, boolean active, int round, int status, String city);

	@Query(value = "select id from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city in"
			+ "(select district from partnerhubmapping where active =:active and userid in "
			+ "(select id from users where active =:active and name =:hub)) and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate));", nativeQuery = true)
	List<Long> getIdByStartDateAndEndDateAndHub(String fund, boolean active, String hub, LocalDate startDate,
			LocalDate endDate);

	@Query(value = "select id from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city in"
			+ "(select district from partnerhubmapping where active =:active) and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate));", nativeQuery = true)
	List<Long> getIdByStartDateAndEndDate(String fund, boolean active, LocalDate startDate, LocalDate endDate);

	@Query(value = "select id from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and startupid in (select userid from startupapplication where acceptscstterms = true "
			+ "and active =:active and city = :city and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate));", nativeQuery = true)
	List<Long> getIdByCityAndStartDateAndEndDate(String fund, boolean active, String city, LocalDate startDate,
			LocalDate endDate);

	@Query(value = "select id from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city in"
			+ "(select district from partnerhubmapping where active =:active and userid in "
			+ "(select id from users where active =:active and name =:hub)))", nativeQuery = true)
	List<Long> getIdByHub(String fund, boolean active, String hub);

	@Query(value = "select id from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active)", nativeQuery = true)
	List<Long> getIdByFundAndActive(String fund, boolean active);

	@Query(value = "select id from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and startupid in (select userid from startupapplication where acceptscstterms = true and active =:active and city = :city)", nativeQuery = true)
	List<Long> getIdByCity(String fund, boolean active, String city);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active "
			+ "and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate) group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAndCreatedtimestampBetween(String fund, boolean active,
			LocalDate startDate, LocalDate endDate);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) <= 7 THEN 1 ELSE 0 END) AS less_7_days, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) > 7 THEN 1 ELSE 0 END) AS greater_7_days "
			+ "FROM startuppartner sp, startupstatushistory ssh WHERE sp.fund like '%' || :fund || '%' AND sp.active = :active "
			+ "and ssh.startup_id = sp.startupid and ssh.active = :active and sp.selected = ssh.to_status "
			+ "and sp.createdtimestamp >= (:startDate) and sp.createdtimestamp <= (:endDate) GROUP BY sp.round, sp.selected "
			+ "ORDER BY sp.round, sp.selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndCreatedtimestampBetween(String fund, boolean active, LocalDate startDate,
			LocalDate endDate);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and district =:district "
			+ "and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate) group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAndDistrictAndCreatedtimestampBetween(String fund,
			boolean active, String district, LocalDate startDate, LocalDate endDate);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) <= 7 THEN 1 ELSE 0 END) AS less_7_days, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) > 7 THEN 1 ELSE 0 END) AS greater_7_days "
			+ "FROM startuppartner sp, startupstatushistory ssh WHERE sp.fund like '%' || :fund || '%' and sp.active = :active "
			+ "and sp.district =:district and sp.createdtimestamp >= (:startDate) and sp.createdtimestamp <= (:endDate) "
			+ "and ssh.startup_id = sp.startupid and ssh.active = :active and sp.selected = ssh.to_status "
			+ "GROUP BY sp.round, sp.selected ORDER BY sp.round, sp.selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndHubAndCreatedtimestampBetween(String fund, boolean active, String district,
			LocalDate startDate, LocalDate endDate);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, COUNT(sp.id) "
			+ "FROM startuppartner sp " + "WHERE sp.fund like '%' || :fund || '%' " + "AND sp.active = :active "
			+ "AND sp.district = :district " + "AND sp.createdtimestamp BETWEEN :startDate AND :endDate "
			+ "GROUP BY sp.round, sp.selected " + "ORDER BY sp.round, round_selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndHubAndCreatedtimestampBetweenForBarChart(String fund, boolean active,
			String district, LocalDate startDate, LocalDate endDate);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and partnerorinvestorid =:partnerid "
			+ "and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate) group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAndPartneridAndCreatedtimestampBetween(String fund,
			boolean active, long partnerid, LocalDate startDate, LocalDate endDate);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) <= 7 THEN 1 ELSE 0 END) AS less_7_days, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) > 7 THEN 1 ELSE 0 END) AS greater_7_days "
			+ "FROM startuppartner sp, startupstatushistory ssh WHERE sp.fund like '%' || :fund || '%' AND sp.active = :active "
			+ "and sp.partnerorinvestorid =:partnerid and sp.createdtimestamp >= (:startDate) and sp.createdtimestamp <= (:endDate) "
			+ "and ssh.startup_id = sp.startupid and ssh.active = :active and sp.selected = ssh.to_status "
			+ "GROUP BY sp.round, sp.selected ORDER BY sp.round, sp.selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndPartneridAndCreatedtimestampBetween(String fund, boolean active,
			long partnerid, LocalDate startDate, LocalDate endDate);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActive(String fund, boolean active);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) <= 7 THEN 1 ELSE 0 END) AS less_7_days, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) > 7 THEN 1 ELSE 0 END) AS greater_7_days "
			+ "FROM startuppartner sp, startupstatushistory ssh WHERE sp.fund like '%' || :fund || '%' AND sp.active = :active "
			+ "and ssh.startup_id = sp.startupid and ssh.active = :active and sp.selected = ssh.to_status "
			+ "GROUP BY sp.round, sp.selected ORDER BY sp.round, sp.selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActive(String fund, boolean active);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and district =:district group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAndInvestorId(String fund, boolean active,
			String district);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) <= 7 THEN 1 ELSE 0 END) AS less_7_days, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) > 7 THEN 1 ELSE 0 END) AS greater_7_days "
			+ "FROM startuppartner sp, startupstatushistory ssh WHERE sp.fund like '%' || :fund || '%' AND sp.active = :active "
			+ "and sp.district =:district and ssh.startup_id = sp.startupid and ssh.active = :active  and sp.selected = ssh.to_status "
			+ "GROUP BY sp.round, sp.selected ORDER BY sp.round, sp.selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndDistrict(String fund, boolean active, String district);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and partnerorinvestorid =:partnerid group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAndInvestorId(String fund, boolean active,
			long partnerid);

	@Query(value = "SELECT CONCAT(sp.round, '-', sp.selected) AS round_selected, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) <= 7 THEN 1 ELSE 0 END) AS less_7_days, "
			+ "SUM(CASE WHEN EXTRACT(DAY FROM (CURRENT_DATE - ssh.createdtime)) > 7 THEN 1 ELSE 0 END) AS greater_7_days "
			+ "FROM startuppartner sp, startupstatushistory ssh WHERE sp.fund like '%' || :fund || '%' AND sp.active = :active and "
			+ "sp.partnerorinvestorid =:partnerid and ssh.startup_id = sp.startupid and ssh.active = :active and "
			+ "sp.selected = ssh.to_status GROUP BY sp.round, sp.selected ORDER BY sp.round, sp.selected", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndInvestorId(String fund, boolean active, long partnerid);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and partnerorinvestorid =:partnerid and createdtimestamp >= CURRENT_DATE - INTERVAL '7 days' group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAnd7Days(String fund, boolean active, long partnerid);

	@Query(value = "select round,selected, count(*) from startuppartner where fund like '%' || :fund || '%' and active =:active and partnerorinvestorid =:partnerid and createdtimestamp >= CURRENT_DATE - INTERVAL '7 days' group by round,selected", nativeQuery = true)
	List<Object[]> getCountByRoundandStatusFundContainsAndActiveAnd15Days(String fund, boolean active, long partnerid);

	@Query(value = "select * from startuppartner where fund like '%' || :fund || '%' and active =:active", nativeQuery = true)
	List<StartupPartnerModel> getListUsingFundContainsAndActive(String fund, boolean active);

	List<StartupPartnerModel> findByPartnerorinvestoridAndFundAndSelectedAndActive(long id, String fund, int status,
			boolean active);

	List<StartupPartnerModel> findByActiveAndStartupidAndFundNotContains(boolean active, Long startupsid, String fund);

	@Query(value = "update startuppartner set round =:round, selected =:selected where active =:active and startupid =:startupId returning "
			+ "(select selected from startuppartner where active =:active and startupid =:startupId and fund =:fund) as existingselected, "
			+ "selected as updatedselected, modifiedby, modifiedtimestamp", nativeQuery = true)
	Map<String, Integer> updateRoundAndSelectedUsingActiveAcndStartupid(int round, int selected, boolean active,
			long startupId, String fund);

	@Query(value = "select * from startuppartner where fund like '%' || :fund || '%' and active =:active and startupid =:id", nativeQuery = true)
	List<StartupPartnerModel> getListUsingFundContainsAndStartupidAndActive(String fund, long id, boolean active);

	Page<StartupPartnerModel> findByStartupidInAndFundContainsAndStartupname(List<Long> startupIdList, String string,
			String searchString, Pageable paging);

	Page<StartupPartnerModel> findByStartupidInAndFundContainsAndStartupnameContainsIgnoreCase(List<Long> startupIdList,
			String string, String searchString, Pageable paging);

	List<StartupPartnerModel> findByActiveAndFund(boolean active, String fund);

	List<StartupPartnerModel> findByActiveAndFundAndPartnerorinvestorid(boolean active, String fund, long id);

	@Query(value = "select count(sprj.*) from startuppartner s  join panelrounds p on s.partnerorinvestorid  = p.partnerid and s.active = p.active "
			+ "join panelroundjury prj on prj.panelroundsid  = p.id  and prj.active = p.active "
			+ "join startuppanelroundjury sprj on sprj.panelroundjuryid = prj.id  and s.startupid = sprj.startupid and sprj.active = p.active "
			+ "where p.active = :active and p.name = :roundname and prj.juryid= :id and s.selected = :selected and s.fund = :fund and sprj.status = :status", nativeQuery = true)
	Integer getEvaluatorsStartupCount(boolean active, String roundname, long id, int selected, String fund, int status);

	@Query(value = "select s.* from startuppartner s  join panelrounds p on s.partnerorinvestorid  = p.partnerid and s.active = p.active "
			+ "join panelroundjury prj on prj.panelroundsid  = p.id  and prj.active = p.active "
			+ "join startuppanelroundjury sprj on sprj.panelroundjuryid = prj.id  and s.startupid = sprj.startupid and sprj.active = p.active "
			+ "where p.active = :active and p.name = :roundname and prj.juryid= :id and s.selected = :selected and s.fund = :fund and sprj.status = :status and sprj.absent =:absent AND LOWER(s.startupname) LIKE LOWER('%' || :startupname || '%') "
			+ "", nativeQuery = true)
	Page<StartupPartnerModel> getEvaluatorsStartupSearchString(boolean active, String roundname, long id, int selected,
			String fund, int status, boolean absent, String startupname, Pageable paging);

	@Query(value = "select s.* from startuppartner s  join panelrounds p on s.partnerorinvestorid  = p.partnerid and s.active = p.active "
			+ "join panelroundjury prj on prj.panelroundsid  = p.id  and prj.active = p.active "
			+ "join startuppanelroundjury sprj on sprj.panelroundjuryid = prj.id  and s.startupid = sprj.startupid and sprj.active = p.active "
			+ "where p.active = :active and p.name = :roundname and prj.juryid= :id and s.selected = :selected and s.fund = :fund and sprj.status = :status and sprj.absent =:absent "
			+ "", nativeQuery = true)
	Page<StartupPartnerModel> getEvaluatorsStartup(boolean active, String roundname, long id, int selected, String fund,
			int status, boolean absent, Pageable paging);

	@Query(value = """
			SELECT
			    CONCAT(sp.round, '-', sp.selected) AS round_selected,
			    COUNT(sp.id)
			FROM
			    startuppartner sp
			WHERE
			    sp.fund like '%' || :fund || '%'
			    AND sp.active = :active
			    AND sp.partnerorinvestorid = :partnerId
			    AND sp.createdtimestamp BETWEEN :startDate AND :endDate
			GROUP BY
			    sp.round, sp.selected
			ORDER BY
			    sp.round, round_selected
			""", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndPartneridAndCreatedtimestampBetweenForBarChart(String fund, boolean active,
			long partnerId, LocalDate startDate, LocalDate endDate);

	@Query(value = """
			SELECT
			    CONCAT(sp.round, '-', sp.selected) AS round_selected,
			    COUNT(sp.id)
			FROM
			    startuppartner sp
			WHERE
			    sp.fund like '%' || :fund || '%'
			    AND sp.active = :active
			    AND sp.createdtimestamp BETWEEN :startDate AND :endDate
			GROUP BY
			    sp.round, sp.selected
			ORDER BY
			    sp.round, round_selected
			""", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndCreatedtimestampBetweenForBarChart(String fund, boolean active,
			LocalDate startDate, LocalDate endDate);

	@Query(value = """
			SELECT
			    CONCAT(sp.round, '-', sp.selected) AS round_selected,
			    COUNT(sp.id)
			FROM
			    startuppartner sp
			WHERE
			    sp.fund like '%' || :fund || '%'
			    AND sp.active = :active
			    AND sp.district = :district
			GROUP BY
			    sp.round, sp.selected
			ORDER BY
			    sp.round, round_selected
			""", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndDistrictForBarChart(String fund, boolean active, String district);

	@Query(value = """
			SELECT
			    CONCAT(sp.round, '-', sp.selected) AS round_selected,
			    COUNT(sp.id)
			FROM
			    startuppartner sp
			WHERE
			    sp.fund like '%' || :fund || '%'
			    AND sp.active = :active
			    AND sp.partnerorinvestorid = :partnerid
			GROUP BY
			    sp.round, sp.selected
			ORDER BY
			    sp.round, round_selected
			""", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveAndInvestorIdForBarChart(String fund, boolean active, long partnerid);

	@Query(value = """
			SELECT
			    CONCAT(sp.round, '-', sp.selected) AS round_selected,
			    COUNT(sp.id)
			FROM
			    startuppartner sp
			WHERE
			    sp.fund like '%' || :fund || '%'
			    AND sp.active = :active
			GROUP BY
			    sp.round, sp.selected
			ORDER BY
			    sp.round, round_selected
			""", nativeQuery = true)
	List<Object[]> getCountByFundAndActiveForBarChart(String fund, boolean active);

//	@Query(value = "SELECT COUNT(DISTINCT sp.startupid) " + "FROM startuppartner sp " + "JOIN startupstatushistory ssh "
//			+ "    ON ssh.startup_id = sp.startupid " + "    AND ssh.active = true "
//			+ "    AND sp.selected = ssh.to_status " + "WHERE sp.fund LIKE CONCAT('%', :fund, '%') "
//			+ "    AND ssh.createdtime < CURRENT_DATE - INTERVAL '7 days' " + "    AND sp.selected = :status "
//			+ "    AND sp.active = :active", nativeQuery = true)
//	Long getGreaterThan7DaysCountByFundAndActive(String fund, boolean active, long status);
//	
//	@Query(value = """
//			    SELECT COUNT(DISTINCT sp.startupid)
//			    FROM startuppartner sp
//			    WHERE sp.fund LIKE CONCAT('%', :fund, '%')
//			        AND sp.selected = :status
//			        AND sp.active = :active
//			        AND NOT EXISTS (
//			            SELECT 1 FROM startupstatushistory ssh
//			            WHERE ssh.startup_id = sp.startupid
//			                AND ssh.active = true
//			                AND ssh.to_status = sp.selected
//			                AND ssh.createdtime >= CURRENT_DATE - INTERVAL '7 days'
//			        )
//			""", nativeQuery = true)
//	Long getGreaterThan7DaysCountByFundAndActive(String fund, boolean active, long status);

	@Query(value = """
			    SELECT COUNT(DISTINCT sp.startupid)
			    FROM startuppartner sp
			    WHERE sp.fund LIKE CONCAT('%', :fund, '%')
			        AND sp.selected = :status
			        AND sp.active = :active
			        AND NOT EXISTS (
			            SELECT 1 FROM startupstatushistory ssh
			            WHERE ssh.startup_id = sp.startupid
			                AND ssh.active = true
			                AND ssh.to_status = sp.selected
			                AND DATE(ssh.createdtime) >= CURRENT_DATE - CAST(:days AS INTEGER) * INTERVAL '1 day'
			        )
			""", nativeQuery = true)
	Long getGreaterThan7DaysCountByFundAndActive(String fund, boolean active, long status, long days);

	@Query(value = """
			SELECT
			    sp.startupid,
			    sp.startupname,
			    u.email,
			    sa.applicationno
			FROM startuppartner sp
			JOIN users u ON sp.startupid = u.id
			   JOIN startupapplication sa
			   ON sa.userid = u.id
			WHERE sp.fund LIKE CONCAT('%', :fund, '%')
			    AND sp.selected = :status
			     AND u.active = :active
			    AND sp.active = :active
			    AND NOT EXISTS (
			        SELECT 1
			        FROM startupstatushistory ssh
			        WHERE ssh.startup_id = sp.startupid
			            AND ssh.active = true
			            AND ssh.to_status = sp.selected
			            AND ssh.createdtime > CURRENT_DATE - CAST(:days AS INTEGER) * INTERVAL '1 day'
			    )
			""", nativeQuery = true)
	List<Object[]> getStartupListFundAndActive(String fund, boolean active, long status, long days);

	@Query(value = "select count(sprj.*) from startuppartner s  join panelrounds p on s.partnerorinvestorid  = p.partnerid and s.active = p.active "
			+ "join panelroundjury prj on prj.panelroundsid  = p.id  and prj.active = p.active "
			+ "join startuppanelroundjury sprj on sprj.panelroundjuryid = prj.id  and s.startupid = sprj.startupid and sprj.active = p.active "
			+ "where p.active = :active and p.name = :roundname and prj.juryid= :id and s.selected = :selected and s.fund = :fund and sprj.status = :status and sprj.absent = :absent", nativeQuery = true)
	Integer getEvaluatorsStartupCountByAbsent(boolean active, String roundname, long id, int selected, String fund,
			int status, boolean absent);

	StartupPartnerModel findByStartupidAndFundContainsAndActive(long id, String string, boolean b);

	List<StartupPartnerModel> findByPartnerorinvestoridAndActiveAndStartupnameContainsIgnoreCase(long id, boolean b,
			String searchString);

	StartupPartnerModel findByFundAndStartupidAndActive(String string, long id, boolean b);

}
