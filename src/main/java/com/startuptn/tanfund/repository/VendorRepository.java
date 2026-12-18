package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.VendorModel;

@Repository
public interface VendorRepository extends JpaRepository<VendorModel, Integer> {

	VendorModel findByIdAndActive(long id, boolean active);

	List<VendorModel> findByStartupapplicationidAndActive(long id, boolean active);
}
