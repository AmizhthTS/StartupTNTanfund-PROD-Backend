package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.startuptn.tanfund.entitymodel.MentorshipCycleModel;

public interface MentorshipCycleRepository extends JpaRepository<MentorshipCycleModel, Long> {

	MentorshipCycleModel findByMentoridAndStartupidAndActive(long id, long userid, boolean b);

	@Query(value = "select startupid from mentorshipcycle where active = :active and undermentorship = :undermentorship", nativeQuery = true)
	List<Long> getStartupIdList(boolean undermentorship, boolean active);

	MentorshipCycleModel findByStartupidAndActive(Long undermentorship, boolean active);

}