package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupBorrowingsModel;

@Repository
public interface StartupBorrowingsRepository extends JpaRepository<StartupBorrowingsModel, Long> {

	StartupBorrowingsModel findByIdAndActive(long id, boolean active);

	List<StartupBorrowingsModel> findByStartupapplicationidAndActive(long id, boolean active);

}
