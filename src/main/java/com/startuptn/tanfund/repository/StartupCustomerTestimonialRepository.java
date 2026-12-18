package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialModel;

@Repository
public interface StartupCustomerTestimonialRepository extends JpaRepository<StartupCustomerTestimonialModel, Integer> {

	List<StartupCustomerTestimonialModel> findByStartupapplicationidAndActive(long id, boolean active);
	
	@Modifying
	@Query(value = "delete from startupcustomertestimonial where id =:id and active =:active", nativeQuery = true)
	void deleteStartupCustomerTestimonial(@Param("id") long id, @Param("active") boolean active);

}
