package com.playnova.security;

import com.playnova.modules.auth.model.PrincipalType;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AuthPrincipal implements UserDetails {

	private final String id;
	private final String username;
	private final PrincipalType principalType;
	private final List<String> roles;
	private final List<String> permissions;
	private final boolean active;

	public AuthPrincipal(
			String id,
			String username,
			PrincipalType principalType,
			List<String> roles,
			List<String> permissions,
			boolean active
	) {
		this.id = id;
		this.username = username;
		this.principalType = principalType;
		this.roles = roles == null ? List.of() : List.copyOf(roles);
		this.permissions = permissions == null ? List.of() : List.copyOf(permissions);
		this.active = active;
	}

	public String getId() {
		return id;
	}

	public PrincipalType getPrincipalType() {
		return principalType;
	}

	public List<String> getRoles() {
		return roles;
	}

	public List<String> getPermissions() {
		return permissions;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Stream<GrantedAuthority> roleAuthorities = roles.stream()
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role));
		Stream<GrantedAuthority> permissionAuthorities = permissions.stream()
				.map(SimpleGrantedAuthority::new);
		return Stream.concat(roleAuthorities, permissionAuthorities).toList();
	}

	@Override
	public String getPassword() {
		return "";
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return active;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return active;
	}
}
