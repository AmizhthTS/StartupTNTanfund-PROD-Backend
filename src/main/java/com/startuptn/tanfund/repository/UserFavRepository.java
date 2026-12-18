package com.startuptn.tanfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.UserFavModel;

@Repository
public interface UserFavRepository extends JpaRepository<UserFavModel, Long> {

	UserFavModel findByUseridAndActiveAndTypeContainsAndFav(long id, boolean b, String type, boolean f);

	UserFavModel findByUseridAndActiveAndTypeContains(long id, boolean b, String type);

}
