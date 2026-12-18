package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupProductsModel;

@Repository
public interface StartupProductsRepository extends JpaRepository<StartupProductsModel, Integer> {

	List<StartupProductsModel> findByStartupapplicationid(long id);

	StartupProductsModel findById(long id);

	@Modifying
	@Query(value = "delete from startupproducts where id =:id and active =:active", nativeQuery = true)
	void deleteStartupProducts(@Param("id") long id, @Param("active") boolean active);

	List<StartupProductsModel> findByStartupapplicationidAndActive(long id, boolean active);

	StartupProductsModel findByIdAndActive(long id, boolean active);
}