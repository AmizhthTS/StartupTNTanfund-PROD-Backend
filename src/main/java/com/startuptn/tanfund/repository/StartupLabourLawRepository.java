package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupLabourLawModel;


@Repository
public interface StartupLabourLawRepository extends JpaRepository<StartupLabourLawModel, Long>{

	StartupLabourLawModel findByIdAndActive(long id, boolean b);

	List<StartupLabourLawModel> findByStartupapplicationidAndActive(long id, boolean b);

}
