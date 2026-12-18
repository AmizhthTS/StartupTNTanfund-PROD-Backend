package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupDirecIntCompaniesModel;

@Repository
public interface StartupDirecIntCompaniesRepository extends JpaRepository<StartupDirecIntCompaniesModel, Integer> {

	StartupDirecIntCompaniesModel findByIdAndActive(long id, boolean active);

	List<StartupDirecIntCompaniesModel> findByStartupapplicationidAndActive(long id, boolean active);
}