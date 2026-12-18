package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupBorrowingsActivityModel;

@Repository
public interface StartupBorrowingsActivityRepository extends JpaRepository<StartupBorrowingsActivityModel, Long>{

}
