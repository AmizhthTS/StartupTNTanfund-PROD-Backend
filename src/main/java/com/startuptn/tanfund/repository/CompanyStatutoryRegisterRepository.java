package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.CompanyStatutoryRegisterModel;

@Repository
public interface CompanyStatutoryRegisterRepository extends JpaRepository<CompanyStatutoryRegisterModel, Long> {

	CompanyStatutoryRegisterModel findByIdAndActive(long id, boolean active);

	List<CompanyStatutoryRegisterModel> findByStartupapplicationidAndActive(long startupAppId, boolean active);

}
