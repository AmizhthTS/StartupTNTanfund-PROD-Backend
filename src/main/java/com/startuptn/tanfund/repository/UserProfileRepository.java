package com.startuptn.tanfund.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import com.startuptn.tanfund.entitymodel.UserProfileModel;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfileModel, Integer> {

	List<UserProfileModel> findByPreferredsectorsContainsIgnoreCase(String prefSector);

	List<UserProfileModel> findByInvestticketsizeContainsIgnoreCase(String investticketsize);

	List<UserProfileModel> findByRevenuestageContainsIgnoreCase(String revenuestage);

	List<UserProfileModel> findByInvestmentinstrumenttypeContainsIgnoreCase(String investmentinstrumenttype);

	List<UserProfileModel> findByStartupstagesContainsIgnoreCase(String startupstage);

	List<UserProfileModel> findByFundingstatusesContainsIgnoreCase(String fundingstatus);

	List<UserProfileModel> findByGeopreferencesContainsIgnoreCase(String geopreferences);

	List<UserProfileModel> findByBusinessmodelsContainsIgnoreCase(String businessmodels);

	List<UserProfileModel> findByOrganizationtypeContainsIgnoreCase(String organizationtype);

	List<UserProfileModel> findByAccepttermsandconditions(boolean flag);

	UserProfileModel findByUserid(long userId);

	UserProfileModel findById(long id);

	Page<UserProfileModel> findByRoleidAndAccepttermsandconditions(int roleid, boolean accept, Pageable paging);

	UserProfileModel findByUseridAndOrganizationtypeContainingIgnoreCase(long userid, String searchString);

	Page<UserProfileModel> findByAccepttermsandconditionsAndRoleid(boolean accept, int roleid, Pageable paging);

	Page<UserProfileModel> findByAccepttermsandconditionsAndOrganizationtypeContainsIgnoreCaseAndRoleid(boolean accept,
			String organizationtype, int roleid, Pageable paging);

	@Query(value = "select userid from userprofile where roleid =:roleid and lower(preferredsectors) like '%' || :sector || '%' and userid in (:useridlist)", nativeQuery = true)
	List<Long> getByRoleidAndPreferredsectorsAndUserid(int roleid, String sector, List<Long> useridlist);

	@Query(value = "select userid from userprofile where lower(preferredsectors) like '%' || :sector || '%' and userid in (:useridlist)", nativeQuery = true)
	List<Long> getByPreferredsectorsAndUserid(String sector, List<Long> useridlist);

	UserProfileModel findByUseridAndOrganizationtypeContainsIgnoreCase(long userId, String organizationtype);

	@Query(value = "select id from users where active = :active and id in (select userid from userprofile where roleid =:roleid and organizationtype = :organizationtype)", nativeQuery = true)
	List<Long> getUserIdListByProfile(int roleid, String organizationtype, boolean active);

	@Query(value = "select id from users where active = :active and id in (select userid from userprofile where roleid =:roleid and organizationtype != :organizationtype)", nativeQuery = true)
	List<Long> getUserIdListByProfileNot(int roleid, String organizationtype, boolean active);

	Page<UserProfileModel> findByUseridInAndAccepttermsandconditions(List<Long> userIdList, boolean accept,
			Pageable paging);

}