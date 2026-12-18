package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationModel;


@Repository
public interface ComplaintsAndLitigationRepository extends JpaRepository<ComplaintsAndLitigationModel, Long>{

	ComplaintsAndLitigationModel findByIdAndActive(long id, boolean b);

	List<ComplaintsAndLitigationModel> findByStartupapplicationidAndActive(long id, boolean b);

}
