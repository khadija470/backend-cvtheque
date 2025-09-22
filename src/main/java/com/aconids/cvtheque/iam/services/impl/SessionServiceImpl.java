package com.aconids.cvtheque.iam.services.impl;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.iam.security.SessionContext;
import com.aconids.cvtheque.iam.services.interfaces.IAuthorizationManagerService;
import com.aconids.cvtheque.iam.dto.UserSessionDto;
import com.aconids.cvtheque.iam.services.interfaces.SessionService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SessionServiceImpl implements SessionService {

    private final SessionContext sessionContext;
    private final UtilisateurRepository utilisateurRepository;
    private final IAuthorizationManagerService authorizationManagerService;

    @Override
    public UserSessionDto getOrLoad() {
        AuthInfo auth = extractFromJwtOnly();

        if (sessionContext.isRegistered(auth.login)) {
            return sessionContext.find(auth.login).orElseThrow();
        }

        Utilisateur me = utilisateurRepository.findByMatricule(auth.login)
                .orElseThrow(() -> new DomainException("utilisateur.me.notFound", auth.login));

        Long   serviceId   = me.getService() != null ? me.getService().getId() : null;
        Long userId = me.getId();

        // permissions à partir des groupes (on ignore Internal/*)
        Map<String, Object> perms = new HashMap<>();
        List<String> memory = new ArrayList<>();
        for (String g : auth.groups) {
            if (g != null && !g.startsWith("Internal/")) {
                authorizationManagerService.fetchRolePermissions(perms, g, memory);
            }
        }

        UserSessionDto dto = new UserSessionDto(
                auth.login, auth.firstName, auth.lastName, auth.email,
                auth.groups, perms, serviceId, userId
        );
        sessionContext.register(dto);
        return dto;
    }

    @Override
    public void evictCurrent() {
        AuthInfo auth = extractFromJwtOnly();
        sessionContext.evict(auth.login);
    }

    private record AuthInfo(String login, String firstName, String lastName, String email, List<String> groups) {}

    private AuthInfo extractFromJwtOnly() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (!(a instanceof JwtAuthenticationToken t)) throw new DomainException("security.auth.jwt.required");
        Jwt jwt = (Jwt) t.getPrincipal();

        String login = firstNonBlank(jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("sub"));
        if (login == null) throw new DomainException("security.token.missing.username");

        String first = jwt.getClaimAsString("given_name");
        String last  = jwt.getClaimAsString("family_name");
        String email = jwt.getClaimAsString("email");

        List<String> groups = extractGroups(jwt.getClaim("groups"), jwt.getClaim("roles"), t.getAuthorities());
        return new AuthInfo(login, first, last, email, groups);
    }

    @SuppressWarnings("unchecked")
    private List<String> extractGroups(Object groupsClaim, Object rolesClaim, Collection<? extends GrantedAuthority> authorities) {
        List<String> out = new ArrayList<>();
        if (groupsClaim instanceof Collection<?> c) for (Object o : c) if (o != null) out.add(o.toString());
        else if (groupsClaim instanceof String s) Arrays.stream(s.split("[,\\s]+")).filter(t -> !t.isBlank()).forEach(out::add);
        if (out.isEmpty() && rolesClaim instanceof Collection<?> c2) for (Object o : c2) if (o != null) out.add(o.toString());
        if (out.isEmpty() && authorities != null) for (GrantedAuthority ga : authorities) if (ga!=null && ga.getAuthority()!=null) out.add(ga.getAuthority());
        return out;
    }

    private String firstNonBlank(String... v) { if (v==null) return null; for (String s: v) if (s!=null && !s.isBlank()) return s; return null; }
}
