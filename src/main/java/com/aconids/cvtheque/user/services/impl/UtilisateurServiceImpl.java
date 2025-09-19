package com.aconids.cvtheque.user.services.impl;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.UtilisateurMapper;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.user.model.EtatCivil;
import com.aconids.cvtheque.user.repo.EtatCivilRepository;
import com.aconids.cvtheque.user.repo.ServiceRepository;
import com.aconids.cvtheque.user.services.interfaces.IService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import com.aconids.cvtheque.iam.services.interfaces.IamService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurUpdateDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@RequiredArgsConstructor
public class UtilisateurServiceImpl implements IUtilisateurService {

    private final UtilisateurRepository repo;
    private final UtilisateurMapper mapper;
    private final IamService iam;
    private final ServiceRepository serviceRepository;
    private final EtatCivilRepository etatCivilRepository;

    @Override
    @Transactional
    public ResponseUtilisateurDto createUser(RequestUtilisateurDto dto) {
        if (repo.existsByEmailIgnoreCase(dto.email()))
            throw new DomainException("utilisateur.duplicate.email");
        repo.findByMatricule(dto.matricule()).ifPresent(u -> { throw new DomainException("utilisateur.duplicate.matricule"); });
        // 1) IAM: création
        String iamId = iam.createRemoteUser(
                dto.matricule(), dto.prenom(), dto.nom(),
                dto.email().toLowerCase(), dto.telephone()
        );
        // 2) IAM: assignation rôle(s) — utilise op: "add"
        try {
        if (dto.roleName() != null && !dto.roleName().isBlank()) {
                iam.addUserToRole(dto.matricule(), dto.roleName());
            }
        } catch (DomainException e) {
            // compensation IAM si l’assignation échoue
            iam.deleteRemoteUserById(iamId);
            throw e;
        }
        // 3) DB: persist uniquement après IAM OK
        try {
            com.aconids.cvtheque.user.model.Service service = serviceRepository.findById(dto.idService())
                    .orElseThrow(() -> new IllegalArgumentException("service.notFound"));
            EtatCivil etatCivil = etatCivilRepository.findById(dto.idEtatCivil())
                    .orElseThrow(() -> new IllegalArgumentException("etatcivil.notFound"));
            Utilisateur entity = Utilisateur.builder()
                    .matricule(dto.matricule())
                    .prenom(dto.prenom())
                    .nom(dto.nom())
                    .email(dto.email().toLowerCase())
                    .telephone(dto.telephone())
                    .service(service)
                    .etatCivil(etatCivil)
                    .dateNaissance(dto.dateNaissance())
                    .actif(true)
                    .build();
            Utilisateur saved = repo.save(entity);
            return new ResponseUtilisateurDto(
                    saved.getId(),
                    saved.getPrenom(),
                    saved.getNom(),
                    saved.getEmail(),
                    saved.getTelephone(),
                    saved.getMatricule(),
                    dto.roleName()
            );
        } catch (Exception dbEx) {
            // compensation IAM si la DB échoue
            iam.deleteRemoteUserById(iamId);
            throw new DomainException("utilisateur.create.failed");
        }
    }

    @Override
    @Transactional
    public void activateOrdeactivate(String matricule,boolean enabled) {
        iam.setEnabled(matricule, enabled);
        repo.findByMatricule(matricule).ifPresent(u -> {
            boolean before = u.isActif();
            u.setActif(enabled);
            try {
                repo.save(u);
            } catch (Exception e) {
                // rollback IAM
                try { iam.setEnabled(matricule, before); } catch (Exception ignored) {}
                throw new DomainException("utilisateur.status.update.failed");
            }
        });
    }


    @Override
    @Transactional(readOnly = true)
    public ResponseUtilisateurDto getProfile() {
        Jwt jwt = getJwtOrThrow();

        // login depuis le token (ordre de préférence)
        String login = firstNonBlank(
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("name"),
                jwt.getClaimAsString("sub")
        );
        if (login == null) {
            throw new DomainException("security.token.missing.username");
        }

        Utilisateur u = repo.findByMatricule(login)
                .orElseThrow(() -> new DomainException("utilisateur.me.notFound", login));
        // Rôles depuis le JWT (évite un call SCIM)
        List<String> roles = extractRoles(jwt);
        String mainRole = pickMainRole(roles);

        return new ResponseUtilisateurDto(
                u.getId(),
                u.getPrenom(),
                u.getNom(),
                u.getEmail(),
                u.getTelephone(),
                u.getMatricule(),
                mainRole
        );
    }

    /* ---------- helpers ---------- */

    private Jwt getJwtOrThrow() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken t)) {
            throw new DomainException("security.unauthenticated");
        }
        return (Jwt) t.getPrincipal();
    }

    private List<String> extractRoles(Jwt jwt) {
        Object raw = jwt.getClaim("groups");
        if (raw instanceof Collection<?> c) {
            List<String> out = new ArrayList<>();
            for (Object o : c) if (o != null) out.add(o.toString());
            return out;
        }
        if (raw instanceof String s) {
            return Arrays.stream(s.split("[,\\s]+"))
                    .filter(token -> !token.isBlank())
                    .toList();
        }
        Object raw2 = jwt.getClaim("roles");
        if (raw2 instanceof Collection<?> c2) {
            List<String> out = new ArrayList<>();
            for (Object o : c2) if (o != null) out.add(o.toString());
            return out;
        }
        return List.of();
    }

    private String pickMainRole(List<String> roles) {
        if (roles == null || roles.isEmpty()) return null;
        // on évite les rôles techniques WSO2
        return roles.stream()
                .filter(r -> r != null && !r.startsWith("Internal/"))
                .findFirst()
                .orElse(null);
    }

    private String firstNonBlank(String... vals) {
        if (vals == null) return null;
        for (String v : vals) if (v != null && !v.isBlank()) return v;
        return null;
    }

    @Override
    @Transactional
    public ResponseUtilisateurDto update(RequestUtilisateurUpdateDto dto) {
        Utilisateur current = repo.findById(dto.id()).orElseThrow(() -> new DomainException("utilisateur.notFound"));
        String newEmail = dto.email().toLowerCase();
        if (!current.getEmail().equalsIgnoreCase(newEmail) && repo.existsByEmailIgnoreCase(newEmail))
            throw new DomainException("utilisateur.duplicate.email");
        iam.updateUserAttributes(current.getMatricule(), dto.prenom(), dto.nom(), newEmail, dto.telephone());
        // DB
        com.aconids.cvtheque.user.model.Service service = serviceRepository.findById(dto.idService())
                .orElseThrow(() -> new IllegalArgumentException("service.notFound"));
        EtatCivil etatCivil = etatCivilRepository.findById(dto.idEtatCivil())
                .orElseThrow(() -> new IllegalArgumentException("etatcivil.notFound"));
        current.setPrenom(dto.prenom());
        current.setNom(dto.nom());
        current.setEmail(newEmail);
        current.setTelephone(dto.telephone());
        current.setService(service);
        current.setEtatCivil(etatCivil);
        current.setDateNaissance(dto.dateNaissance());
        Utilisateur saved = repo.save(current);
        return new ResponseUtilisateurDto(
                saved.getId(),
                saved.getPrenom(),
                saved.getNom(),
                saved.getEmail(),
                saved.getTelephone(),
                saved.getMatricule(),
                dto.roleName()
        );



    }


}
