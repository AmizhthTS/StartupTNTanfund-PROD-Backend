package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerModel;

public interface StartupBusinessCustomerRepository extends JpaRepository<StartupBusinessCustomerModel, Long> {

	List<StartupBusinessCustomerModel> findByStartupapplicationidAndActive(long id, boolean b);

	StartupBusinessCustomerModel findByIdAndActive(long id, boolean b);
}
