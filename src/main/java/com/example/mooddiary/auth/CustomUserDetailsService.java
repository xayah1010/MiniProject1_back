package com.example.mooddiary.auth;

import com.example.mooddiary.dao.UserDao;
import com.example.mooddiary.dto.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
	private final UserDao userDao;
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		var u = userDao.findByEmail(email);
		if(u==null) throw new UsernameNotFoundException("user not found");
		return new CustomUserDetails(u);
	}
}
