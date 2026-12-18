package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPolicyModel;


@Repository
public interface StartupPolicyRepository extends JpaRepository<StartupPolicyModel, Long>{

	StartupPolicyModel findByIdAndActive(long id, boolean b);

	List<StartupPolicyModel> findByStartupapplicationidAndActive(long id, boolean b);

}
