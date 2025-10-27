package com.example.mooddiary.auth;

import com.example.mooddiary.dto.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

//com/example/mooddiary/auth/CustomUserDetails.java
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {
	private final User user;
	public Long getId(){ return user.getId(); }
	@Override public String getUsername(){ return user.getEmail(); }
	@Override public String getPassword(){ return user.getPasswordHash(); }
	@Override public Collection<? extends GrantedAuthority> getAuthorities(){ return List.of(); }
	@Override public boolean isAccountNonExpired(){ return true; }
	@Override public boolean isAccountNonLocked(){ return true; }
	@Override public boolean isCredentialsNonExpired(){ return true; }
	@Override public boolean isEnabled(){ return true; }
}

