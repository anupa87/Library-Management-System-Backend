package com.rest_api.fs14backend.SecurityConfig;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;
import java.util.UUID;

/** Spring Security user that also carries the library user's id. */
public class LibraryUserDetails extends User {

  private final UUID userId;

  public LibraryUserDetails(UUID userId, String email, String password, Collection<? extends GrantedAuthority> authorities) {
    super(email, password, authorities);
    this.userId = userId;
  }

  public UUID getUserId() {
    return userId;
  }

  public boolean isAdmin() {
    return getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
  }
}
