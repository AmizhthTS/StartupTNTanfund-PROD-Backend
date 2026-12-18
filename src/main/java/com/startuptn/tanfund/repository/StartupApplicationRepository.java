package com.startuptn.tanfund.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupApplicationModel;

@Repository
public interface StartupApplicationRepository
		extends JpaRepository<StartupApplicationModel, Integer>, JpaSpecificationExecutor<StartupApplicationModel> {

	StartupApplicationModel findByUseridAndActive(long userid, boolean active);

	StartupApplicationModel findByIdAndActive(long id, boolean active);

	List<StartupApplicationModel> findByPannumberAndActive(String pan, boolean active);

	List<StartupApplicationModel> findByCertificatenumberAndActive(String cin, boolean active);

	List<StartupApplicationModel> findByBusinessmodelContainingIgnoreCaseAndActive(String businessmodels,
			boolean active);

	@Query(value = "select userid from startupapplication where accepttermsandconditions =:accept and active =:active", nativeQuery = true)
	List<Long> getIdsByAccepttermsandconditionsAndActive(@Param("accept") boolean accept,
			@Param("active") boolean active);

	Page<StartupApplicationModel> findByUseridIn(List<Long> startupsList, Pageable paging);

	List<StartupApplicationModel> findByUseridInAndActive(List<Long> startupsList, boolean active);

	@Query(value = "select userid from startupapplication where active = :active and accepttermsandconditions = :acceptterms and accepttanseedterms =:accepttanseed order by userid asc", nativeQuery = true)
	List<Long> getIdsByActiveAndAcceptTermsAndConditionsAndAcceptTanseedTerms(@Param("active") boolean active,
			@Param("acceptterms") boolean acceptterms, @Param("accepttanseed") boolean accepttanseed);

	StartupApplicationModel findByUserid(long userid);

	@Query(value = "select userid from startupapplication where accepttanseedterms =:accept and active =:active", nativeQuery = true)
	List<Long> getStartupIdsByAcceptTanseedTermsAndActive(@Param("accept") boolean accept,
			@Param("active") boolean active);

	@Query(value = "select userid from startupapplication where accepttanseedterms =:active and active =:active and startupcategory =:category and sector in (:sectors) and userid in (:ids)", nativeQuery = true)
	List<Long> getStartupIdsByCategoryAndSector(boolean active, String category, List<String> sectors, List<Long> ids);

	@Query(value = "select userid from startupapplication where accepttanseedterms =:active and active =:active and startupcategory = :category and userid in (:ids)", nativeQuery = true)
	List<Long> getStartupIdsByCategory(boolean active, String category, List<Long> ids);

	@Query(value = "select userid from startupapplication where accepttanseedterms =:active and active =:active and sector in (:sectors) and userid in (:ids)", nativeQuery = true)
	List<Long> getStartupIdsBySector(boolean active, List<String> sectors, List<Long> ids);

	Page<StartupApplicationModel> findByAccepttanseedtermsAndTanseedass(boolean terms, boolean assoc, Pageable paging);

	Page<StartupApplicationModel> findByAccepttanseedtermsAndTanseedassAndStartupcategory(boolean terms, boolean assoc,
			String category, Pageable paging);

	Page<StartupApplicationModel> findByAccepttanseedtermsAndTanseedassAndSectorIn(boolean terms, boolean assoc,
			List<String> sector, Pageable paging);

	Page<StartupApplicationModel> findByAccepttanseedtermsAndTanseedassAndStartupcategoryAndSectorIn(boolean terms,
			boolean assoc, String category, List<String> sector, Pageable paging);

	@Query(value = "select startuplogoname from startupapplication where userid = :userid and active =:active", nativeQuery = true)
	String getLogoName(@Param("userid") long userid, @Param("active") boolean active);

	@Query(value = "select userid from startupapplication where userid in (:userid) and active =:active and (accepttermsandconditions =:accept or acceptscstterms =:accept or accepttanseedterms =:accept)", nativeQuery = true)
	List<Long> getStartupIdsByAcceptTermsAndActive(boolean accept, boolean active, List<Long> userid);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndStartupstageAndRevenustageAndCity(List<Long> userid,
			List<String> sector, String startupstage, String revenuestage, String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndStartupstageAndRevenustage(List<Long> userid,
			List<String> sector, String startupstage, String revenuestage, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndStartupstageAndCity(List<Long> userid,
			List<String> sector, String startupstage, String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndStartupstage(List<Long> userid, List<String> sector,
			String startupstage, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndRevenustageAndCity(List<Long> userid, List<String> sector,
			String revenuestage, String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndRevenustage(List<Long> userid, List<String> sector,
			String revenuestage, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorInAndCity(List<Long> userid, List<String> sector, String city,
			Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndSectorIn(List<Long> userid, List<String> sector, Pageable paging);

	// Without Sector
	Page<StartupApplicationModel> findByUseridInAndStartupstageAndRevenustageAndCity(List<Long> userid,
			String startupstage, String revenuestage, String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndStartupstageAndRevenustage(List<Long> userid, String startupstage,
			String revenuestage, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndStartupstageAndCity(List<Long> userid, String startupstage,
			String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndStartupstage(List<Long> userid, String startupstage,
			Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndRevenustageAndCity(List<Long> userid, String revenuestage,
			String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndRevenustage(List<Long> userid, String revenuestage, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndCity(List<Long> userid, String city, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndThroughinvestorconnectAndActive(List<Long> userids, boolean active,
			boolean c, Pageable paging);

	Page<StartupApplicationModel> findByThroughinvestorconnectAndActive(boolean active, boolean c, Pageable paging);

	Page<StartupApplicationModel> findByUseridInAndThroughinvestorconnectAndSectorInAndActive(List<Long> userids,
			boolean active, List<String> sectors, boolean c, Pageable paging);

	Page<StartupApplicationModel> findBySectorInAndThroughinvestorconnectAndActive(List<String> sectors, boolean active,
			boolean c, Pageable paging);

	List<StartupApplicationModel> findByActiveAndCity(boolean active, String city);

	@Query(value = "select count(*) from startupapplication where acceptscstterms = true and active =:active and city =:city and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate)", nativeQuery = true)
	int getStartupCountUsingActiveAndCity(boolean active, String city, LocalDate startDate, LocalDate endDate);

	@Query(value = "select count(*) from startupapplication where acceptscstterms = true and active =:active and city =:city", nativeQuery = true)
	int getStartupCountUsingActiveAndCityV2(boolean active, String city);

	@Query(value = "select count(*) from startupapplication where active =:active and city is not null and acceptscstterms = true and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate)", nativeQuery = true)
	int getStartupCountUsingActive(boolean active, LocalDate startDate, LocalDate endDate);

	@Query(value = "select count(*) from startupapplication where active =:active and city is not null and acceptscstterms = true", nativeQuery = true)
	int getStartupCountUsingActiveV3(boolean active);

	@Query(value = "select count(*) from startupapplication where acceptscstterms = true and active =:active and city in(select district from partnerhubmapping\r\n"
			+ " where active =:active and userid in (select id from users where active =:active and name =:hub))\r\n"
			+ "  and createdtimestamp >= (:startDate) and createdtimestamp <= (:endDate)", nativeQuery = true)
	int getStartupCountUsingActiveAndHubDistricts(boolean active, String hub, LocalDate startDate, LocalDate endDate);

	@Query(value = "select count(*) from startupapplication where acceptscstterms = true and active =:active and city in(select district from partnerhubmapping\r\n"
			+ " where active =:active and userid in (select id from users where active =:active and name =:hub))", nativeQuery = true)
	int getStartupCountUsingActiveAndHubDistrictsV4(boolean active, String hub);

	@Query(value = "select userid from startupapplication where active =:active and acceptscstterms = true", nativeQuery = true)
	List<Long> getUseridBySCSTAccept(boolean active);

}