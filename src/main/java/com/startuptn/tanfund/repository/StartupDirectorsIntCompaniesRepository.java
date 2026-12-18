package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesModel;


@Repository
public interface StartupDirectorsIntCompaniesRepository extends JpaRepository<StartupDirectorsIntCompaniesModel, Long>{

	StartupDirectorsIntCompaniesModel findByIdAndActive(long id, boolean b);

	List<StartupDirectorsIntCompaniesModel> findByStartupapplicationidAndActive(long id, boolean b);


}
