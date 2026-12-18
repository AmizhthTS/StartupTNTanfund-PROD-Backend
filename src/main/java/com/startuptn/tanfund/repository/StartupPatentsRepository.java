package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPatentsModel;

@Repository
public interface StartupPatentsRepository extends JpaRepository<StartupPatentsModel, Long> {

	StartupPatentsModel findByIdAndActive(Long id, boolean b);

	List<StartupPatentsModel> findByStartupapplicationidAndActive(long id, boolean active);

}