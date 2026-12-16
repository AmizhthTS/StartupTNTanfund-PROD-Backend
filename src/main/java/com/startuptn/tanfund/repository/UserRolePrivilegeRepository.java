package com.startuptn.tanfund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.startuptn.tanfund.entitymodel.UserRolePrivilegeModel;

@Repository
public interface UserRolePrivilegeRepository extends JpaRepository<UserRolePrivilegeModel, Integer> {

	@Query(value = "select up.privilege from privileges up, userroleprivilege urp"
			+ " where up.id = urp.privilegeid and up.active = :active"
			+ " and urp.active = :active and urp.roleid = :roleId", nativeQuery = true)
	List<String> findByRoleidAndActive(long roleId, boolean active);

}