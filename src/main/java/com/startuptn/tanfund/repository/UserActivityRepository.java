package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.startuptn.tanfund.entitymodel.UserActivityModel;

public interface UserActivityRepository extends JpaRepository<UserActivityModel, Long> {

	@Query(value = "select * from useractivity where status = :status and userid =:userid order by id desc limit 1", nativeQuery = true)
	UserActivityModel getByUserIdAndStatusOrderByIdDesc(@Param("status") String status, @Param("userid") long userid);
}
