package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupBranchesModel;


@Repository
public interface StartupBranchesRepository extends JpaRepository<StartupBranchesModel, Long>{

	StartupBranchesModel findByIdAndActive(long id, boolean b);

	List<StartupBranchesModel> findByStartupapplicationidAndActive(long id, boolean b);

}
