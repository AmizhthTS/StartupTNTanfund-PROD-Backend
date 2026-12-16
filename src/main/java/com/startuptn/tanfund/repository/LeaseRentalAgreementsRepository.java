package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.LeaseRentalAgreementsModel;

@Repository
public interface LeaseRentalAgreementsRepository extends JpaRepository<LeaseRentalAgreementsModel, Long> {

	LeaseRentalAgreementsModel findByIdAndActive(long id, boolean active);

	List<LeaseRentalAgreementsModel> findByStartupapplicationidAndActiveOrderByCreatedtimestamp(long id, boolean active);

	List<LeaseRentalAgreementsModel> findByStartupapplicationidAndActive(long startupid, boolean active);

}
