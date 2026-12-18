package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.AdminMentorshipCycleModel;

public interface AdminMentorshipCycleRepository extends JpaRepository<AdminMentorshipCycleModel, Long> {

	AdminMentorshipCycleModel findByAdminidAndStartupidAndActive(long id, long userid, boolean b);

	@Query(value = "select startupid from adminmentorshipcycle where active = :active and undermentorship = :undermentorship", nativeQuery = true)
	List<Long> getStartupIdList(boolean undermentorship, boolean active);

	AdminMentorshipCycleModel findByStartupidAndActive(Long undermentorship, boolean active);

}