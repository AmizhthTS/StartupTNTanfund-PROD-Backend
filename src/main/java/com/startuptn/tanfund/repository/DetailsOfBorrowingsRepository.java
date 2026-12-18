package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsModel;


@Repository
public interface DetailsOfBorrowingsRepository extends JpaRepository<DetailsOfBorrowingsModel, Long>{

	DetailsOfBorrowingsModel findByIdAndActive(long id, boolean b);

	List<DetailsOfBorrowingsModel> findByStartupapplicationidAndActive(long id, boolean b);


}
