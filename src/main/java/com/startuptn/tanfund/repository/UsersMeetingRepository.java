package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.UsersMeetingModel;

@Repository
public interface UsersMeetingRepository extends JpaRepository<UsersMeetingModel, Long> {

	@Query(value = "select meetingid from usersmeeting where userid =:userid and active =:active and startupid = :startupid", nativeQuery = true)
	List<String> getMeetingIdByUserIdAndStartupid(long userid, boolean active, long startupid);

	UsersMeetingModel findByMeetingidAndActive(String meetingId, boolean active);

}