package com.rest_api.fs14backend.SecurityConfig;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.util.function.Supplier;

/** Allows a request on /users/{userId} when the caller is that user, or an admin. */
public final class SelfOrAdmin implements AuthorizationManager<RequestAuthorizationContext> {

  public static final SelfOrAdmin INSTANCE = new SelfOrAdmin();

  private SelfOrAdmin() {
  }

  @Override
  public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext context) {
    Authentication auth = authentication.get();
    if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof LibraryUserDetails user)) {
      return new AuthorizationDecision(false);
    }
    boolean isAdmin = user.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    String requestedId = context.getVariables().get("userId");
    return new AuthorizationDecision(isAdmin || user.getUserId().toString().equals(requestedId));
  }
}
