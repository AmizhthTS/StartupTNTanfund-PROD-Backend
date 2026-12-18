package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.MaterialAgreementsModel;


@Repository
public interface MaterialAgreementsRepository extends JpaRepository<MaterialAgreementsModel, Long> {

	MaterialAgreementsModel findByIdAndActive(long id, boolean b);

	List<MaterialAgreementsModel> findByStartupapplicationidAndActive(long id, boolean b);

}
