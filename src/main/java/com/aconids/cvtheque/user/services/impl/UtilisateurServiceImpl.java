package com.aconids.cvtheque.user.services.impl;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.UtilisateurMapper;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.iam.dto.UserSessionDto;
import com.aconids.cvtheque.iam.services.interfaces.SessionService;
import com.aconids.cvtheque.user.model.EtatCivil;
import com.aconids.cvtheque.user.repo.EtatCivilRepository;
import com.aconids.cvtheque.user.repo.ServiceRepository;
import com.aconids.cvtheque.user.resources.requests.UserSearchRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
import static com.aconids.cvtheque.user.specs.UtilisateurSpecifications.*;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements IUtilisateurService {

    private final UtilisateurRepository repo;
    private final UtilisateurMapper mapper;
    private final IamService iam;
    private final ServiceRepository serviceRepository;
    private final EtatCivilRepository etatCivilRepository;
    private final SessionService sessionService;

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
                    saved.isActif(),
                    saved.getService().getId(),
                    saved.getService().getNom()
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
    public Page<ResponseUtilisateurDto> search(UserSearchRequest req) {
        // 1) Service racine : paramètre ou service du connecté
        Long rootServiceId = req.serviceId();
        if (rootServiceId == null) {
            UserSessionDto me = sessionService.getOrLoad();
            rootServiceId = me.serviceId();
            if (rootServiceId == null) throw new DomainException("utilisateur.me.service.notFound");
        }

        // 2) Collecte des ids (racine + descendants) via CTE Postgres
        List<Long> serviceIds = serviceRepository.findSubtreeIds(rootServiceId);

        // 3) Build de la Specification
        Specification<Utilisateur> spec = Specification.<Utilisateur>unrestricted()
                .and(inServiceIn(serviceIds))
                .and(matriculeContains(req.matricule()))
                .and(prenomContains(req.prenom()))
                .and(nomContains(req.nom()))
                .and(emailContains(req.email()))
                .and(telephoneContains(req.telephone()));

        // 4) Pagination & tri
        int page = (req.page() != null && req.page() >= 0) ? req.page() : 0;
        int size = (req.size() != null && req.size() > 0) ? Math.min(req.size(), 200) : 50;
        Pageable pageable = PageRequest.of(page, size, parseSort(req.sort()));

        // 5) Exécution + mapping DTO
        Page<Utilisateur> p = repo.findAll(spec, pageable);
        Page<ResponseUtilisateurDto> out = p.map(u ->
                new ResponseUtilisateurDto(
                        u.getId(),
                        u.getPrenom(),
                        u.getNom(),
                        u.getEmail(),
                        u.getTelephone(),
                        u.getMatricule(),
                        u.isActif(),
                        u.getService() != null ? u.getService().getId() : null,
                        u.getService() != null ? u.getService().getNom() : null
                )
        );
        return out;
    }

    private Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Order.asc("nom"), Sort.Order.asc("prenom"));
        }
        String[] toks = sortParam.split(",");
        if (toks.length % 2 != 0) return Sort.by("nom").ascending();

        Sort sort = Sort.unsorted();
        for (int i = 0; i < toks.length; i += 2) {
            String prop = toks[i].trim();
            String dir  = toks[i+1].trim().toLowerCase();
            sort = sort.and("desc".equals(dir) ? Sort.by(prop).descending() : Sort.by(prop).ascending());
        }
        return sort;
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
                saved.isActif(),
                saved.getService().getId(),
                saved.getService().getNom()
        );



    }


}
