package com.startuptn.tanfund.repository;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupMilestoneModel;

@Repository
public interface StartupMilestoneRepository extends JpaRepository<StartupMilestoneModel, Long> {

	StartupMilestoneModel findByIdAndActive(long milestoneMetricId, boolean active);

	Page<StartupMilestoneModel> findByNameContainsIgnoreCaseAndStartupidAndActive(String searchString, long startupId,
			boolean active, Pageable paging);

	Page<StartupMilestoneModel> findByStartupidAndActive(long startupId, boolean active, Pageable paging);

	List<StartupMilestoneModel> findByActiveAndStartupid(boolean active, long startupId);

	@Query(value = "select * from startupmilestone where active =:active and name =:name "
			+ "and startupid =:startupid order by id desc limit 1", nativeQuery = true)
	StartupMilestoneModel getExtistingMilestoneUsingNameAndStatus(boolean active, String name, long startupid);

	List<StartupMilestoneModel> findByActiveAndFavourite(boolean active, boolean favourite);

	StartupMilestoneModel findByActiveAndMetrictrack(boolean active, String metricTrack);

	@Query(value = "select sm.* from startupmilestone sm, startuppmtnotification spn where sm.active = true and sm.currentlyachieved < sm.target "
			+ "and spn.active =:active and sm.id = spn.milestoneid and spn.status =:status and spn.currentstatus =:currentStatus and sm.id in (:id)", nativeQuery = true)
	List<StartupMilestoneModel> getInprogressMilestoneDetails(boolean active, int status, int currentStatus,
			List<Long> id);

	@Query(value = "select sm.* from startupmilestone sm, startuppmtnotification spn where sm.active =:active and sm.currentlyachieved < sm.target "
			+ "and spn.active =:active and sm.id = spn.milestoneid and spn.status =:status and spn.currentstatus =:currentStatus and sm.id in (:id)", nativeQuery = true)
	List<StartupMilestoneModel> getRequstedMilestoneDetails(boolean active, int status, int currentStatus,
			List<Long> id);

	@Query(value = "select * from startupmilestone sm where sm.active =:active and sm.currentlyachieved >= sm.target and sm.id in (:id)", nativeQuery = true)
	List<StartupMilestoneModel> getAchivedMilestoneDetails(boolean active, List<Long> id);

	Page<StartupMilestoneModel> findByNameContainsIgnoreCaseAndStartupidAndActiveAndCreatedtimestampBetween(
			String searchString, long startupId, boolean active, ZonedDateTime startDateTime, ZonedDateTime endDateTime,
			Pageable paging);

	Page<StartupMilestoneModel> findByStartupidAndActiveAndCreatedtimestampBetween(long startupId, boolean active,
			ZonedDateTime startDateTime, ZonedDateTime endDateTime, Pageable paging);

}
