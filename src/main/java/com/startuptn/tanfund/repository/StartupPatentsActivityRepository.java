package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.StartupPatentsActivityModel;

@Repository
public interface StartupPatentsActivityRepository extends JpaRepository<StartupPatentsActivityModel, Long>{

}
