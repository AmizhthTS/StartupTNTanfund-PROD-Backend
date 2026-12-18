package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsActivityModel;

@Repository
public interface DetailsOfBorrowingsActivityRepository extends JpaRepository<DetailsOfBorrowingsActivityModel, Long>{

}
