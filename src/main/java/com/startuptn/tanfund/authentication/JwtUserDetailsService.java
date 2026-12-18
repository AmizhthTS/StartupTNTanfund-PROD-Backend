package com.startuptn.tanfund.authentication;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.UserRolePrivilegeRepository;
import com.startuptn.tanfund.repository.RolesRepository;

@Service
public class JwtUserDetailsService implements UserDetailsService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RolesRepository userRoleRepository;

	@Autowired
	private UserRolePrivilegeRepository userRolePrivilegeRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		List<SimpleGrantedAuthority> grantedAuthorities = new ArrayList<SimpleGrantedAuthority>();
		UserModel userModel = null;
		try {
			userModel = userRepository.findByUsernameAndActive(username, true);
			if (userModel == null) {
				throw new UsernameNotFoundException("Invalid username " + username);
			} else {

				RolesModel userRoleModel = userRoleRepository.findByIdAndActive(userModel.getRoleid(), true);
				
				List<String> privileges = userRolePrivilegeRepository.findByRoleidAndActive(userModel.getRoleid(), true);
				
				for (String privilege : privileges) {  
					grantedAuthorities.add(new SimpleGrantedAuthority(privilege));
				}
				grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_"+userRoleModel.getRole()));
				return new UserDefinedUser(userModel.getUsername(), userModel.getPassword(), userModel.isEnabled(),
						true, true, true, grantedAuthorities, userRoleModel.getRole());
			}
		} catch (Exception e) {
			logger.error("Exception in loadUserByUsername :: " + e.getMessage());
			return new User(userModel.getUsername(), userModel.getPassword(), grantedAuthorities);
		}
	}
}