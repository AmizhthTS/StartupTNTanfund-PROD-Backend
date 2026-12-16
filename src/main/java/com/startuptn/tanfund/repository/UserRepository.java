package com.startuptn.tanfund.repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ErrorLogModel;
import com.startuptn.tanfund.entitymodel.UserModel;

@Repository
public interface UserRepository extends JpaRepository<UserModel, Integer>, JpaSpecificationExecutor<UserModel> {

	UserModel findByUsernameAndActive(String username, boolean active);

	UserModel findByNameAndActive(String username, boolean active);

	UserModel findByEmailIgnoreCaseAndActive(String email, boolean active);

	List<UserModel> findByEmailContainsIgnoreCaseAndActive(String email, boolean active);

	UserModel findByUsernameIgnoreCaseAndActive(String username, boolean active);

	UserModel findByEmailIgnoreCaseAndActiveAndEnabled(String email, boolean active, boolean enabled);

	UserModel findByUsernameAndActiveAndEnabled(String username, boolean active, boolean enabled);

	UserModel findByIdAndActive(long id, boolean active);

	UserModel findByIdAndRoleidAndActive(long id, long roleId, boolean active);

	@Query(value = "select name from users where id =:id and active =:active", nativeQuery = true)
	String getName(@Param("id") long id, @Param("active") boolean active);

	@Query(value = "select name from users where roleid =:roleid and active =:active order by name", nativeQuery = true)
	List<String> getNamesByRole(long roleid, boolean active);

	Page<UserModel> findByRoleidAndActive(long roleId, boolean active, Pageable paging);

	Page<UserModel> findByRoleid(long roleId, Pageable paging);

	Page<UserModel> findByRoleidAndActiveAndNameContainingIgnoreCase(long roleId, boolean active, String searchString,
			Pageable paging);

	Page<UserModel> findByIdInAndActiveAndNameContainingIgnoreCase(List<Long> userid, boolean active,
			String searchString, Pageable paging);

	Page<UserModel> findByActive(boolean active, Pageable paging);

	List<UserModel> findByActiveAndRoleid(boolean active, long roleId);

	List<UserModel> findByActiveAndRoleidOrderByName(boolean active, long roleId);

	@Query(value = "select u.name,u.phone,u.email,u.username,u.id from users u where  u.roleid  = :roleid and u.active = true", nativeQuery = true)
	List<Object[]> startupslist(@Param("roleid") long roleid);

	@Query(value = "select * from users u where "
			+ "u.id in(select s.partnerid  from startuppartner s where s.startupid  = :startupid )", nativeQuery = true)
	List<UserModel> partnersName(@Param("startupid") long startupid);

	Page<UserModel> findByRoleidAndNameContainingIgnoreCase(long roleId, String searchString, Pageable paging);

	UserModel findById(long id);

	UserModel findByIdAndNameContainingIgnoreCaseAndActive(long userid, String searchString, boolean active);

	@Query(value = "select id from users where roleid  = :roleid and active = :active and enabled = true", nativeQuery = true)
	List<Long> getUsersIdListByRoleAndActive(@Param("roleid") long roleid, @Param("active") boolean active);

	@Query(value = "select id from users where active = :active and enabled = :enabled", nativeQuery = true)
	List<Long> getUsersIdListByActiveAndEnabled(boolean active, boolean enabled);

	@Query(value = "SELECT id FROM users WHERE active = :active AND enabled = :active AND LOWER(name) LIKE '%' || :name || '%'", nativeQuery = true)
	List<Long> getUsersIdByActiveAndNameContainsIgnoreCase(@Param("active") boolean active, @Param("name") String name);

	List<UserModel> findByEmailContainsIgnoreCase(String email);

	Page<UserModel> findByNameContainsIgnoreCaseAndRoleid(String name, long roleid, Pageable paging);

	UserModel findByEmailIgnoreCase(String email);

	UserModel findByEmailIgnoreCaseAndRoleidAndActive(String email, long roleid, boolean active);

	Page<UserModel> findByIdInAndActive(List<Long> userid, boolean active, Pageable paging);

	Page<UserModel> findByIdInAndActiveAndRoleid(List<Long> userid, boolean active, long roleid, Pageable paging);

	Page<UserModel> findByActiveAndNameContainingIgnoreCase(boolean active, String searchString, Pageable paging);

	@Query(value = "select id from users where active = :active and createdby = :createdBy and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByCreatedBy(boolean active, String createdBy, ZonedDateTime startDate,
			ZonedDateTime endDate);

	@Query(value = "select id from users where active = :active and createdby != :createdBy and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByCreatedByNot(boolean active, String createdBy, ZonedDateTime startDate,
			ZonedDateTime endDate);

	@Query(value = "select id from users where active = :active and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListBydate(boolean active, ZonedDateTime startDate, ZonedDateTime endDate);

	@Query(value = "select id from users where active = :active order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByActive(boolean active);

	@Query(value = "select id from users where active = :active and createdtimestamp >= :startDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByStartDate(boolean active, ZonedDateTime startDate);

	@Query(value = "select id from users where active = :active and createdtimestamp <= :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByEndDate(boolean active, ZonedDateTime endDate);

	@Query(value = "select id from users where active = :active and id in (:id) and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListBydateAndId(boolean active, List<Long> id, ZonedDateTime startDate, ZonedDateTime endDate);

	@Query(value = "select id from users where active = :active and id in (:id) and createdtimestamp >= :startDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByStartDateAndId(boolean active, List<Long> id, ZonedDateTime startDate);

	@Query(value = "select id from users where active = :active and id in (:id) and createdtimestamp <= :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByEndDateAndId(boolean active, List<Long> id, ZonedDateTime endDate);

	Page<UserModel> findByActiveAndEnabled(boolean active, boolean enabled, Pageable paging);

	Page<UserModel> findByIdInAndCityAndActive(List<Long> userid, String city, boolean active, Pageable paging);

	@Query(value = "select email from users where id in (:id) and active =:active", nativeQuery = true)
	List<String> getEmailListByIdList(List<Long> id, boolean active);

	@Query(value = "SELECT id FROM users WHERE active = :active AND enabled = :active AND LOWER(name) LIKE '%' || :name || '%' AND id in (:ids)", nativeQuery = true)
	List<Long> getUsersIdByActiveAndNameContainsIgnoreCase(boolean active, String name, List<Long> ids);

	@Query(value = "select id from users where active = :active AND id in (:ids) and  createdby = :createdBy and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByCreatedByV2(boolean active, String createdBy, ZonedDateTime startDate,
			ZonedDateTime endDate, List<Long> ids);

	@Query(value = "select id from users where active = :active AND id in (:ids) and createdby != :createdBy and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListByCreatedByNotV2(boolean active, String createdBy, ZonedDateTime startDate,
			ZonedDateTime endDate, List<Long> ids);

	@Query(value = "select id from users where active = :active AND id in (:ids) and createdtimestamp between :startDate and :endDate order by createdtimestamp", nativeQuery = true)
	List<Long> getUsersIdListBydateV2(boolean active, ZonedDateTime startDate, ZonedDateTime endDate, List<Long> ids);

	@Query(value = "select email from users where active =:active and email in (:emailList)", nativeQuery = true)
	List<String> getEmailListUsingActive(boolean active, List<String> emailList);

	@Query(value = "select email from users where active =:active and roleid = :roleid", nativeQuery = true)
	List<String> getEmailListByRole(boolean active, long roleid);

	List<UserModel> findByActiveAndRoleidIn(boolean b, List<Long> roleids);

	@Query(value = "select " + "	u.name as hub, " + "	p.district as city, "
			+ "	COUNT(distinct sa.id) as total_startups, "
			+ "	COUNT(distinct case when sf.community = 'SC' then sf.id end) as founders_sc, "
			+ "	COUNT(distinct case when sf.community = 'ST' then sf.id end) as founders_st, "
			+ "	COUNT(distinct case when sf.gender = 'Male' then sf.id end) as founders_male, "
			+ "	COUNT(distinct case when sf.gender = 'Female' then sa.id end) as founders_female, "
			+ "	COUNT(distinct case when sf.gender = 'Transgender' then sa.id end) as founders_Transgender, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as status_new, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as status_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(4, 9, 12, 14, 15, 19, 23, 25) OR (sp.round = 1 AND sp.selected = 2) then sp.startupid end) as status_rejected, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as phase_screeing, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as phase_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as status_bdd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'LDD-REPORT') then d.parentid end) as status_ldd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'FDD-REPORT') then d.parentid end) as status_fdd, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - COALESCE(sp.modifiedtimestamp, sp.createdtimestamp))) / (3600 * 24)) > 7 and  "
			+ "    sp.round = 1 and sp.selected = 0 then sp.startupid end) as screening_7_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 15 and  "
			+ "   sp.round = 2 and sp.selected in (1, 28, 3) then sp.startupid end) as evaluvation_15_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 45 and  "
			+ "    sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as bdd_45_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'LDD-REPORT') then d.parentid end) as Ldd_60_days, "
			+ "    COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as Fdd_60_days, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_bdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is null and sb.document_name is null  then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_Ldd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "    d.parentid not in (select parentid from documents where type = 'LDD-REPORT')then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null and "
			+ "       d.type = 'LDD-REPORT' and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as pending_Fdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "     d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then sp.startupid end) as pending_startup "
			+ "from users u " + "join partnerhubmapping p on u.id = p.userid and p.active =:active "
			+ "left join startupapplication sa on p.district = sa.city and sa.active =:active and sa.acceptscstterms =:active "
			+ "and (sa.createdtimestamp BETWEEN :fromDateTime AND :toDateTime OR sa.createdtimestamp IS NULL) "
			+ "left join startuppartner sp on sa.userid = sp.startupid and sp.active =:active "
			+ "left join startupfounders sf on sa.id = sf.startupapplicationid and sf.active =:active and CAST(sf.cumulativepercent AS NUMERIC) > 50 "
			+ "left join documents d on d.active =:active and d.parentid = sp.id "
			+ "left join startupbdd sb on sb.active =:active and sb.startupid = sp.startupid " + "where "
			+ "	u.active =:active " + "	and u.name =:hub " + "	and p.active =:active " + "group by "
			+ "	p.district, u.name", nativeQuery = true)
	List<Object[]> getDataUsingHubAndYear(boolean active, ZonedDateTime now, String hub, LocalDateTime fromDateTime,
			LocalDateTime toDateTime);

	@Query(value = "select " + "	u.name as hub, " + "	p.district as city, "
			+ "	COUNT(distinct sa.id) as total_startups, "
			+ "	COUNT(distinct case when sf.community = 'SC' then sf.id end) as founders_sc, "
			+ "	COUNT(distinct case when sf.community = 'ST' then sf.id end) as founders_st, "
			+ "	COUNT(distinct case when sf.gender = 'Male' then sf.id end) as founders_male, "
			+ "	COUNT(distinct case when sf.gender = 'Female' then sa.id end) as founders_female, "
			+ "	COUNT(distinct case when sf.gender = 'Transgender' then sa.id end) as founders_Transgender, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as status_new, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as status_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(4, 9, 12, 14, 15, 19, 23, 25) OR (sp.round = 1 AND sp.selected = 2) then sp.startupid end) as status_rejected, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as phase_screeing, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as phase_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as status_bdd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'LDD-REPORT') then d.parentid end) as status_ldd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'FDD-REPORT') then d.parentid end) as status_fdd, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - COALESCE(sp.modifiedtimestamp, sp.createdtimestamp))) / (3600 * 24)) > 7 and  "
			+ "    sp.round = 1 and sp.selected = 0 then sp.startupid end) as screening_7_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 15 and  "
			+ "    sp.round = 2 and sp.selected in (1, 28, 3) then sp.startupid end) as evaluvation_15_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 45 and  "
			+ "    sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as bdd_45_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'LDD-REPORT') then d.parentid end) as Ldd_60_days, "
			+ "    COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as Fdd_60_days, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_bdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is null and sb.document_name is null  then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_Ldd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "    d.parentid not in (select parentid from documents where type = 'LDD-REPORT')then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null and "
			+ "       d.type = 'LDD-REPORT' and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as pending_Fdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "     d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then sp.startupid end) as pending_startup "
			+ "from users u " + "join partnerhubmapping p on u.id = p.userid and p.active =:active "
			+ "left join startupapplication sa on p.district = sa.city and sa.active =:active and sa.acceptscstterms =:active "
			+ "left join startuppartner sp on sa.userid = sp.startupid and sp.active =:active "
			+ "left join startupfounders sf on sa.id = sf.startupapplicationid and sf.active =:active and CAST(sf.cumulativepercent AS NUMERIC) > 50 "
			+ "left join documents d on d.active =:active and d.parentid = sp.id "
			+ "left join startupbdd sb on sb.active =:active and sb.startupid = sp.startupid " + "where "
			+ "	u.active =:active " + "	and u.name =:hub " + "	and p.active =:active " + "group by "
			+ "	p.district, u.name", nativeQuery = true)
	List<Object[]> getDataUsingHub(boolean active, ZonedDateTime now, String hub);

	@Query(value = "select " + "	u.name as hub, " + "	p.district as city, "
			+ "	COUNT(distinct sa.id) as total_startups, "
			+ "	COUNT(distinct case when sf.community = 'SC' then sf.id end) as founders_sc, "
			+ "	COUNT(distinct case when sf.community = 'ST' then sf.id end) as founders_st, "
			+ "	COUNT(distinct case when sf.gender = 'Male' then sf.id end) as founders_male, "
			+ "	COUNT(distinct case when sf.gender = 'Female' then sa.id end) as founders_female, "
			+ "	COUNT(distinct case when sf.gender = 'Transgender' then sa.id end) as founders_Transgender, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as status_new, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as status_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(4, 9, 12, 14, 15, 19, 23, 25) OR (sp.round = 1 AND sp.selected = 2) then sp.startupid end) as status_rejected, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as phase_screeing, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as phase_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as status_bdd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'LDD-REPORT') then d.parentid end) as status_ldd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'FDD-REPORT') then d.parentid end) as status_fdd, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - COALESCE(sp.modifiedtimestamp, sp.createdtimestamp))) / (3600 * 24)) > 7 and  "
			+ "    sp.round = 1 and sp.selected = 0 then sp.startupid end) as screening_7_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 15 and  "
			+ "   sp.round = 2 and sp.selected in (1, 28, 3) then sp.startupid end) as evaluvation_15_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 45 and  "
			+ "    sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as bdd_45_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'LDD-REPORT') then d.parentid end) as Ldd_60_days, "
			+ "    COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as Fdd_60_days, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_bdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is null and sb.document_name is null  then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_Ldd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "    d.parentid not in (select parentid from documents where type = 'LDD-REPORT')then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null and "
			+ "       d.type = 'LDD-REPORT' and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as pending_Fdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "     d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then sp.startupid end) as pending_startup "
			+ "from users u " + "join partnerhubmapping p on u.id = p.userid and p.active =:active "
			+ "left join startupapplication sa on p.district = sa.city and sa.active =:active and sa.acceptscstterms =:active "
			+ "and (sa.createdtimestamp BETWEEN :fromDateTime AND :toDateTime OR sa.createdtimestamp IS NULL) "
			+ "left join startuppartner sp on sa.userid = sp.startupid and sp.active =:active "
			+ "left join startupfounders sf on sa.id = sf.startupapplicationid and sf.active =:active and CAST(sf.cumulativepercent AS NUMERIC) > 50 "
			+ "left join documents d on d.active =:active and d.parentid = sp.id "
			+ "left join startupbdd sb on sb.active =:active and sb.startupid = sp.startupid " + "where "
			+ "	u.active =:active " + "	and p.active =:active " + "group by " + "	p.district, u.name "
			+ "order by u.name	", nativeQuery = true)
	List<Object[]> getDataUsingHubAllAndYear(boolean active, ZonedDateTime now, LocalDateTime fromDateTime,
			LocalDateTime toDateTime);

	@Query(value = "select " + "	u.name as hub, " + "	p.district as city, "
			+ "	COUNT(distinct sa.id) as total_startups, "
			+ "	COUNT(distinct case when sf.community = 'SC' then sf.id end) as founders_sc, "
			+ "	COUNT(distinct case when sf.community = 'ST' then sf.id end) as founders_st, "
			+ "	COUNT(distinct case when sf.gender = 'Male' then sf.id end) as founders_male, "
			+ "	COUNT(distinct case when sf.gender = 'Female' then sa.id end) as founders_female, "
			+ "	COUNT(distinct case when sf.gender = 'Transgender' then sa.id end) as founders_Transgender, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as status_new, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as status_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(4, 9, 12, 14, 15, 19, 23, 25) OR (sp.round = 1 AND sp.selected = 2) then sp.startupid end) as status_rejected, "
			+ "	COUNT(distinct case when sp.round = 1 and sp.selected = 0 then sp.startupid end) as phase_screeing, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in (1, 28) then sp.startupid end) as phase_evaluvation, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as status_bdd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'LDD-REPORT') then d.parentid end) as status_ldd, "
			+ "	COUNT(distinct case when sp.round = 2 and sp.selected = 17 and d.parentid not in (select parentid from documents  "
			+ "      where type = 'FDD-REPORT') then d.parentid end) as status_fdd, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - COALESCE(sp.modifiedtimestamp, sp.createdtimestamp))) / (3600 * 24)) > 7 and  "
			+ "    sp.round = 1 and sp.selected = 0 then sp.startupid end) as screening_7_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 15 and  "
			+ "    sp.round = 2 and sp.selected in (1, 28, 3) then sp.startupid end) as evaluvation_15_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 45 and  "
			+ "    sp.round = 2 and sp.selected in(5, 6, 7, 8) then sp.startupid end) as bdd_45_days, "
			+ "	COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'LDD-REPORT') then d.parentid end) as Ldd_60_days, "
			+ "    COUNT(distinct case when ceil(extract(EPOCH from (:now - sp.modifiedtimestamp)) / (3600 * 24)) > 60 and  "
			+ "    sp.selected = 17 and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as Fdd_60_days, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_bdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected in(5, 6, 7, 8) and sb.response is null and sb.document_name is null  then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null  then sp.startupid "
			+ "    end) as pending_Ldd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "    d.parentid not in (select parentid from documents where type = 'LDD-REPORT')then sp.startupid "
			+ "    end) as pending_startup, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is not null and sb.document_name is not null and "
			+ "       d.type = 'LDD-REPORT' and d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then d.parentid end) as pending_Fdd, "
			+ "    COUNT(distinct case when sp.round = 2 and sp.selected = 17 and sb.response is null and sb.document_name is null and "
			+ "     d.parentid not in (select parentid from documents where type = 'FDD-REPORT') then sp.startupid end) as pending_startup "
			+ "from users u " + "join partnerhubmapping p on u.id = p.userid and p.active =:active "
			+ "left join startupapplication sa on p.district = sa.city and sa.active =:active and sa.acceptscstterms =:active "
			+ "left join startuppartner sp on sa.userid = sp.startupid and sp.active =:active "
			+ "left join startupfounders sf on sa.id = sf.startupapplicationid and sf.active =:active and CAST(sf.cumulativepercent AS NUMERIC) > 50 "
			+ "left join documents d on d.active =:active and d.parentid = sp.id "
			+ "left join startupbdd sb on sb.active =:active and sb.startupid = sp.startupid " + "where "
			+ "	u.active =:active " + "	and p.active =:active " + "group by " + "	p.district, u.name "
			+ "order by u.name	", nativeQuery = true)
	List<Object[]> getDataUsingHubAll(boolean active, ZonedDateTime now);

	List<UserModel> findByActiveAndEmailContainingIgnoreCase(boolean active, String email);

	@Query(value = "select u1.name, sa.city, DENSE_RANK() OVER (ORDER BY u1.name, u.name) AS s_no, u.name, "
			+ "CASE  WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 1 THEN 'i' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 2 THEN 'ii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 3 THEN 'iii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 4 THEN 'iv' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 5 THEN 'v' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 6 THEN 'vi' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 7 THEN 'vii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 8 THEN 'viii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 9 THEN 'ix' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 10 THEN 'x' ELSE 'n/a'END AS evaluator_roman, prj.juryname, "
			+ "JSON_AGG(sprqj.score ORDER BY sprqj.panelroundquestionsjuryid ASC) AS scores, AVG(CAST(sprqj.score AS NUMERIC)) AS avg_score, "
			+ "AVG(AVG(sprqj.score)) OVER (PARTITION BY u.name) AS overall_avg, "
			+ "CASE WHEN sprj.status = 1 THEN 'Yes' ELSE 'No' END AS Recom_BDD,  "
			+ "CASE WHEN sprj.status = 2 THEN 'Yes' ELSE 'No' END AS Recom_men, JSON_AGG(sprqj.remarks) AS remarks "
			+ "from  users u, users u1, partnerhubmapping pm, startupapplication sa, startuppartner sp, "
			+ "startuppanelroundquestionsjury sprqj, panelroundquestionsjury prqj, panelroundjury prj, startuppanelroundjury sprj "
			+ "where u.active =:active and u1.active =:active and pm.active =:active and sa.active =:active and sp.active =:active and "
			+ "sprqj.active =:active and prqj.active =:active and prj.active =:active and u1.id = pm.userid and pm.district = sa.city "
			+ "and sprj.active =:active and u.id = sp.startupid and sa.userid = sp.startupid and sp.round = 2 and sp.selected >= 3 and "
			+ "prqj.id = sprqj.panelroundquestionsjuryid and prj.id = prqj.panelroundjuryid and "
			+ "sprqj.startupid = sp.startupid and u1.name =:hub and pm.district =:district and sprj.panelroundjuryid = prj.id and sprj.startupid = sa.userid "
			+ "and (sa.createdtimestamp BETWEEN :fromDateTime AND :toDateTime OR sa.createdtimestamp IS NULL) "
			+ "group by u1.name, sa.city, u.name, prj.juryname, sprj.status order by u1.name", nativeQuery = true)
	List<Object[]> getRecommendationListUsingHubAndDistrictAndYear(boolean active, String hub, String district,
			LocalDateTime fromDateTime, LocalDateTime toDateTime);

	@Query(value = "select u1.name, sa.city, DENSE_RANK() OVER (ORDER BY u1.name, u.name) AS s_no, u.name, "
			+ "CASE  WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 1 THEN 'i' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 2 THEN 'ii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 3 THEN 'iii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 4 THEN 'iv' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 5 THEN 'v' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 6 THEN 'vi' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 7 THEN 'vii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 8 THEN 'viii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 9 THEN 'ix' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 10 THEN 'x' ELSE 'n/a'END AS evaluator_roman, prj.juryname, "
			+ "JSON_AGG(sprqj.score ORDER BY sprqj.panelroundquestionsjuryid ASC) AS scores, AVG(CAST(sprqj.score AS NUMERIC)) AS avg_score, "
			+ "AVG(AVG(sprqj.score)) OVER (PARTITION BY u.name) AS overall_avg, "
			+ "CASE WHEN sprj.status = 1 THEN 'Yes' ELSE 'No' END AS Recom_BDD,  "
			+ "CASE WHEN sprj.status = 2 THEN 'Yes' ELSE 'No' END AS Recom_men, string_agg(sprqj.remarks, '#' ORDER BY sprqj.panelroundquestionsjuryid) AS remarks "
			+ "from  users u, users u1, partnerhubmapping pm, startupapplication sa, startuppartner sp, "
			+ "startuppanelroundquestionsjury sprqj, panelroundquestionsjury prqj, panelroundjury prj, startuppanelroundjury sprj "
			+ "where u.active =:active and u1.active =:active and pm.active =:active and sa.active =:active and sp.active =:active and "
			+ "sprqj.active =:active and prqj.active =:active and prj.active =:active and u1.id = pm.userid and pm.district = sa.city "
			+ "and sprj.active =:active and u.id = sp.startupid and sa.userid = sp.startupid and sp.round = 2 and sp.selected >= 3 and "
			+ "prqj.id = sprqj.panelroundquestionsjuryid and prj.id = prqj.panelroundjuryid and "
			+ "sprqj.startupid = sp.startupid and u1.name =:hub and pm.district =:district and sprj.panelroundjuryid = prj.id and sprj.startupid = sa.userid "
			+ "group by u1.name, sa.city, u.name, prj.juryname, sprj.status order by u1.name", nativeQuery = true)
	List<Object[]> getRecommendationListUsingHubAndDistrict(boolean active, String hub, String district);

	@Query(value = "select u1.name, sa.city, DENSE_RANK() OVER (ORDER BY u1.name, u.name) AS s_no, u.name, "
			+ "CASE  WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 1 THEN 'i' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 2 THEN 'ii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 3 THEN 'iii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 4 THEN 'iv' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 5 THEN 'v' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 6 THEN 'vi' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 7 THEN 'vii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 8 THEN 'viii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 9 THEN 'ix' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 10 THEN 'x' ELSE 'n/a'END AS evaluator_roman, prj.juryname, "
			+ "JSON_AGG(sprqj.score ORDER BY sprqj.panelroundquestionsjuryid ASC) AS scores, AVG(CAST(sprqj.score AS NUMERIC)) AS avg_score, "
			+ "AVG(AVG(sprqj.score)) OVER (PARTITION BY u.name) AS overall_avg, "
			+ "CASE WHEN sprj.status = 1 THEN 'Yes' ELSE 'No' END AS Recom_BDD,  "
			+ "CASE WHEN sprj.status = 2 THEN 'Yes' ELSE 'No' END AS Recom_men, string_agg(sprqj.remarks, '#' ORDER BY sprqj.panelroundquestionsjuryid) AS remarks "
			+ "from  users u, users u1, partnerhubmapping pm, startupapplication sa, startuppartner sp, "
			+ "startuppanelroundquestionsjury sprqj, panelroundquestionsjury prqj, panelroundjury prj, startuppanelroundjury sprj "
			+ "where u.active =:active and u1.active =:active and pm.active =:active and sa.active =:active and sp.active =:active and "
			+ "sprqj.active =:active and prqj.active =:active and prj.active =:active and u1.id = pm.userid and pm.district = sa.city "
			+ "and sprj.active =:active and u.id = sp.startupid and sa.userid = sp.startupid and sp.round = 2 and sp.selected >= 3 and "
			+ "prqj.id = sprqj.panelroundquestionsjuryid and prj.id = prqj.panelroundjuryid and "
			+ "sprqj.startupid = sp.startupid and u1.name =:hub and sprj.panelroundjuryid = prj.id and sprj.startupid = sa.userid "
			+ "and (sa.createdtimestamp BETWEEN :fromDateTime AND :toDateTime OR sa.createdtimestamp IS NULL) "
			+ "group by u1.name, sa.city, u.name, prj.juryname, sprj.status order by u1.name", nativeQuery = true)
	List<Object[]> getRecommendationListUsingHubAndYear(boolean active, String hub, LocalDateTime fromDateTime,
			LocalDateTime toDateTime);

	@Query(value = "select u1.name, sa.city, DENSE_RANK() OVER (ORDER BY u1.name, u.name) AS s_no, u.name, "
			+ "CASE  WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 1 THEN 'i' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 2 THEN 'ii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 3 THEN 'iii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 4 THEN 'iv' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 5 THEN 'v' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 6 THEN 'vi' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 7 THEN 'vii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 8 THEN 'viii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 9 THEN 'ix' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 10 THEN 'x' ELSE 'n/a'END AS evaluator_roman, prj.juryname, "
			+ "JSON_AGG(sprqj.score ORDER BY sprqj.panelroundquestionsjuryid ASC) AS scores, AVG(CAST(sprqj.score AS NUMERIC)) AS avg_score, "
			+ "AVG(AVG(sprqj.score)) OVER (PARTITION BY u.name) AS overall_avg, "
			+ "CASE WHEN sprj.status = 1 THEN 'Yes' ELSE 'No' END AS Recom_BDD,  "
			+ "CASE WHEN sprj.status = 2 THEN 'Yes' ELSE 'No' END AS Recom_men, string_agg(sprqj.remarks, '#' ORDER BY sprqj.panelroundquestionsjuryid) AS remarks "
			+ "from  users u, users u1, partnerhubmapping pm, startupapplication sa, startuppartner sp, "
			+ "startuppanelroundquestionsjury sprqj, panelroundquestionsjury prqj, panelroundjury prj, startuppanelroundjury sprj "
			+ "where u.active =:active and u1.active =:active and pm.active =:active and sa.active =:active and sp.active =:active and "
			+ "sprqj.active =:active and prqj.active =:active and prj.active =:active and u1.id = pm.userid and pm.district = sa.city "
			+ "and sprj.active =:active and u.id = sp.startupid and sa.userid = sp.startupid and sp.round = 2 and sp.selected >= 3 and "
			+ "prqj.id = sprqj.panelroundquestionsjuryid and prj.id = prqj.panelroundjuryid and "
			+ "sprqj.startupid = sp.startupid and u1.name =:hub and sprj.panelroundjuryid = prj.id and sprj.startupid = sa.userid "
			+ "group by u1.name, sa.city, u.name, prj.juryname, sprj.status order by u1.name", nativeQuery = true)
	List<Object[]> getRecommendationListUsingHub(boolean active, String hub);

	@Query(value = "select u1.name, sa.city, DENSE_RANK() OVER (ORDER BY u1.name, u.name) AS s_no, u.name, "
			+ "CASE  WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 1 THEN 'i' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 2 THEN 'ii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 3 THEN 'iii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 4 THEN 'iv' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 5 THEN 'v' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 6 THEN 'vi' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 7 THEN 'vii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 8 THEN 'viii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 9 THEN 'ix' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 10 THEN 'x' ELSE 'n/a'END AS evaluator_roman, prj.juryname, "
			+ "JSON_AGG(sprqj.score ORDER BY sprqj.panelroundquestionsjuryid ASC) AS scores, AVG(CAST(sprqj.score AS NUMERIC)) AS avg_score, "
			+ "AVG(AVG(sprqj.score)) OVER (PARTITION BY u.name) AS overall_avg, "
			+ "CASE WHEN sprj.status = 1 THEN 'Yes' ELSE 'No' END AS Recom_BDD,  "
			+ "CASE WHEN sprj.status = 2 THEN 'Yes' ELSE 'No' END AS Recom_men, string_agg(sprqj.remarks, '#' ORDER BY sprqj.panelroundquestionsjuryid) AS remarks "
			+ "from  users u, users u1, partnerhubmapping pm, startupapplication sa, startuppartner sp, "
			+ "startuppanelroundquestionsjury sprqj, panelroundquestionsjury prqj, panelroundjury prj, startuppanelroundjury sprj "
			+ "where u.active =:active and u1.active =:active and pm.active =:active and sa.active =:active and sp.active =:active and "
			+ "sprqj.active =:active and prqj.active =:active and prj.active =:active and u1.id = pm.userid and pm.district = sa.city "
			+ "and sprj.active =:active and u.id = sp.startupid and sa.userid = sp.startupid and sp.round = 2 and sp.selected >= 3 and "
			+ "prqj.id = sprqj.panelroundquestionsjuryid and prj.id = prqj.panelroundjuryid and "
			+ "sprqj.startupid = sp.startupid and sprj.panelroundjuryid = prj.id and sprj.startupid = sa.userid "
			+ "group by u1.name, sa.city, u.name, prj.juryname, sprj.status order by u1.name", nativeQuery = true)
	List<Object[]> getRecommendationListUsingActive(boolean active);

	@Query(value = "select u1.name, sa.city, DENSE_RANK() OVER (ORDER BY u1.name, u.name) AS s_no, u.name, "
			+ "CASE  WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 1 THEN 'i' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 2 THEN 'ii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 3 THEN 'iii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 4 THEN 'iv' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 5 THEN 'v' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 6 THEN 'vi' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 7 THEN 'vii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 8 THEN 'viii' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 9 THEN 'ix' "
			+ "WHEN ROW_NUMBER() OVER (PARTITION BY u.name ORDER BY prj.juryname) = 10 THEN 'x' ELSE 'n/a'END AS evaluator_roman, prj.juryname, "
			+ "JSON_AGG(sprqj.score ORDER BY sprqj.panelroundquestionsjuryid ASC) AS scores, AVG(CAST(sprqj.score AS NUMERIC)) AS avg_score, "
			+ "AVG(AVG(sprqj.score)) OVER (PARTITION BY u.name) AS overall_avg, "
			+ "CASE WHEN sprj.status = 1 THEN 'Yes' ELSE 'No' END AS Recom_BDD,  "
			+ "CASE WHEN sprj.status = 2 THEN 'Yes' ELSE 'No' END AS Recom_men, string_agg(sprqj.remarks, '#' ORDER BY sprqj.panelroundquestionsjuryid) AS remarks "
			+ "from  users u, users u1, partnerhubmapping pm, startupapplication sa, startuppartner sp, "
			+ "startuppanelroundquestionsjury sprqj, panelroundquestionsjury prqj, panelroundjury prj, startuppanelroundjury sprj "
			+ "where u.active =:active and u1.active =:active and pm.active =:active and sa.active =:active and sp.active =:active and "
			+ "sprqj.active =:active and prqj.active =:active and prj.active =:active and u1.id = pm.userid and pm.district = sa.city "
			+ "and sprj.active =:active and u.id = sp.startupid and sa.userid = sp.startupid and sp.round = 2 and sp.selected >= 3 and "
			+ "prqj.id = sprqj.panelroundquestionsjuryid and prj.id = prqj.panelroundjuryid and "
			+ "sprqj.startupid = sp.startupid and sprj.panelroundjuryid = prj.id and sprj.startupid = sa.userid "
			+ "and (sa.createdtimestamp BETWEEN :fromDateTime AND :toDateTime OR sa.createdtimestamp IS NULL) "
			+ "group by u1.name, sa.city, u.name, prj.juryname, sprj.status order by u1.name", nativeQuery = true)
	List<Object[]> getRecommendationListUsingYear(boolean active, LocalDateTime fromDateTime, LocalDateTime toDateTime);

	@Query(value = "select u.* from startupmilestone sm, startuppmtnotification spn, users u where sm.active = true "
			+ "and spn.active =:active and spn.status =:status and spn.type =:type and sm.id = spn.milestoneid "
			+ "and sm.startupid = u.id and sm.startupid in (:startupIds) order by spn.createdtime asc", nativeQuery = true)
	Page<UserModel> getUserDetailsUsingMilestone(boolean active, int status, String type, List<Long> startupIds,
			Pageable paging);

}
