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
import org.springframework.data.domain.*;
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
import com.aconids.cvtheque.profiles.resources.responses.ProfilePageResponse;
import com.aconids.cvtheque.profiles.resources.responses.ResponseProfileDto;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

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
    public ProfilePageResponse filterProfiles(int page, int size, String search, String department,
                                              String experience, String location, String education,
                                              String age, String skills, String role,
                                              String sortBy, String sortOrder) {

        List<ResponseProfileDto> hardcodedProfiles = getHardcodedProfileData();

        List<ResponseProfileDto> filteredProfiles = filterProfileData(
                hardcodedProfiles, search, department, experience, location, education, age, skills, role
        );

        filteredProfiles = sortProfileData(filteredProfiles, sortBy, sortOrder);

        Pageable pageable = PageRequest.of(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredProfiles.size());

        List<ResponseProfileDto> pageContent = filteredProfiles.subList(start, end);
        Page<ResponseProfileDto> profilePage = new PageImpl<>(pageContent, pageable, filteredProfiles.size());

        return ProfilePageResponse.builder()
                .profiles(profilePage)
                .totalElements((long) filteredProfiles.size())
                .totalPages(profilePage.getTotalPages())
                .currentPage(page)
                .hasNext(profilePage.hasNext())
                .hasPrevious(profilePage.hasPrevious())
                .build();
    }

    private List<ResponseProfileDto> getHardcodedProfileData() {
        return Arrays.asList(
                ResponseProfileDto.builder()
                        .id(1L)
                        .matricule("000013AC")
                        .name("Marieme SARR")
                        .role("Chef de Division")
                        .department("Contrôle Spécialisé 1")
                        .experience(8)
                        .education("Master Finance")
                        .location("Dakar")
                        .age(35)
                        .skills(Arrays.asList("Contrôleur", "Agent de Poursuite", "Audit"))
                        .avatar("MS")
                        .matchingScore(90)
                        .email("marieme.sarr@dgid.sn")
                        .phone("+221 77 123 45 67")
                        .positions(Arrays.asList(
                                ResponseProfileDto.Position.builder()
                                        .title("Chef de Division")
                                        .period("01/01/2022 à 01/01/2024")
                                        .duration("2 ans")
                                        .build(),
                                ResponseProfileDto.Position.builder()
                                        .title("Chef de Bureau")
                                        .period("01/01/2020 à 01/01/2022")
                                        .duration("2 ans")
                                        .build()
                        ))
                        .nominations(Arrays.asList(
                                ResponseProfileDto.Nomination.builder()
                                        .title("Meilleur Manager")
                                        .year("2024")
                                        .build(),
                                ResponseProfileDto.Nomination.builder()
                                        .title("Décoration")
                                        .year("2022")
                                        .build()
                        ))
                        .lastUpdate(LocalDate.of(2024, 1, 15))
                        .build(),

                ResponseProfileDto.builder()
                        .id(2L)
                        .matricule("000013AH")
                        .name("John DOE")
                        .role("Chef de Bureau")
                        .department("Contrôle Spécialisé 2")
                        .experience(5)
                        .education("Master Droit Fiscal")
                        .location("Thiès")
                        .age(32)
                        .skills(Arrays.asList("Vérificateur", "Contrôleur", "Formation"))
                        .avatar("JD")
                        .matchingScore(80)
                        .email("john.doe@dgid.sn")
                        .phone("+221 77 987 65 43")
                        .positions(Arrays.asList(
                                ResponseProfileDto.Position.builder()
                                        .title("Chef de Bureau")
                                        .period("01/01/2022 à présent")
                                        .duration("2 ans")
                                        .build()
                        ))
                        .nominations(Arrays.asList(
                                ResponseProfileDto.Nomination.builder()
                                        .title("Meilleur Agent")
                                        .year("2022")
                                        .build()
                        ))
                        .lastUpdate(LocalDate.of(2024, 2, 10))
                        .build(),

                ResponseProfileDto.builder()
                        .id(3L)
                        .matricule("000013V")
                        .name("Moussa GUEYE")
                        .role("Chef de Bureau")
                        .department("Contrôle Spécialisé 2")
                        .experience(6)
                        .education("Master Administration")
                        .location("Saint-Louis")
                        .age(38)
                        .skills(Arrays.asList("Vérificateur", "Contrôleur", "Évaluation"))
                        .avatar("MG")
                        .matchingScore(50)
                        .email("moussa.gueye@dgid.sn")
                        .phone("+221 77 456 78 90")
                        .positions(Arrays.asList(
                                ResponseProfileDto.Position.builder()
                                        .title("Chef de Bureau")
                                        .period("01/01/2020 à présent")
                                        .duration("4 ans")
                                        .build()
                        ))
                        .nominations(Arrays.asList(
                                ResponseProfileDto.Nomination.builder()
                                        .title("Décoration")
                                        .year("2022")
                                        .build()
                        ))
                        .lastUpdate(LocalDate.of(2024, 1, 5))
                        .build(),

                ResponseProfileDto.builder()
                        .id(4L)
                        .matricule("000014BC")
                        .name("Aminata TRAORE")
                        .role("Contrôleur Principal")
                        .department("Direction Générale")
                        .experience(12)
                        .education("Master Finance")
                        .location("Dakar")
                        .age(42)
                        .skills(Arrays.asList("Audit", "Contrôle Fiscal", "Gestion d'Équipe"))
                        .avatar("AT")
                        .matchingScore(95)
                        .email("aminata.traore@dgid.sn")
                        .phone("+221 77 111 22 33")
                        .positions(Arrays.asList(
                                ResponseProfileDto.Position.builder()
                                        .title("Contrôleur Principal")
                                        .period("01/01/2020 à présent")
                                        .duration("4 ans")
                                        .build()
                        ))
                        .nominations(Arrays.asList(
                                ResponseProfileDto.Nomination.builder()
                                        .title("Excellence Professionnelle")
                                        .year("2023")
                                        .build(),
                                ResponseProfileDto.Nomination.builder()
                                        .title("Mérite National")
                                        .year("2021")
                                        .build()
                        ))
                        .lastUpdate(LocalDate.of(2024, 2, 20))
                        .build()
        );
    }

    private List<ResponseProfileDto> filterProfileData(List<ResponseProfileDto> profiles,
                                                       String search, String department, String experience,
                                                       String location, String education, String age,
                                                       String skills, String role) {
        return profiles.stream()
                .filter(profile -> search == null || search.trim().isEmpty() ||
                        matchesSearch(profile, search.toLowerCase()))
                .filter(profile -> department == null || department.trim().isEmpty() ||
                        (profile.getDepartment() != null && profile.getDepartment().toLowerCase().contains(department.toLowerCase())))
                .filter(profile -> role == null || role.trim().isEmpty() ||
                        (profile.getRole() != null && profile.getRole().toLowerCase().contains(role.toLowerCase())))
                .filter(profile -> experience == null || experience.trim().isEmpty() ||
                        matchesExperienceRange(profile.getExperience(), experience))
                .filter(profile -> location == null || location.trim().isEmpty() ||
                        (profile.getLocation() != null && profile.getLocation().toLowerCase().contains(location.toLowerCase())))
                .filter(profile -> education == null || education.trim().isEmpty() ||
                        (profile.getEducation() != null && profile.getEducation().toLowerCase().contains(education.toLowerCase())))
                .filter(profile -> age == null || age.trim().isEmpty() ||
                        matchesAgeRange(profile.getAge(), age))
                .filter(profile -> skills == null || skills.trim().isEmpty() ||
                        matchesSkills(profile.getSkills(), skills))
                .collect(Collectors.toList());
    }

    private boolean matchesSearch(ResponseProfileDto profile, String search) {
        return (profile.getName() != null && profile.getName().toLowerCase().contains(search)) ||
                (profile.getEmail() != null && profile.getEmail().toLowerCase().contains(search)) ||
                (profile.getMatricule() != null && profile.getMatricule().toLowerCase().contains(search)) ||
                (profile.getRole() != null && profile.getRole().toLowerCase().contains(search)) ||
                (profile.getDepartment() != null && profile.getDepartment().toLowerCase().contains(search));
    }

    private boolean matchesExperienceRange(Integer experience, String range) {
        if (experience == null) return true;
        String[] parts = range.split("-");
        if (parts.length == 2) {
            try {
                int min = Integer.parseInt(parts[0]);
                int max = Integer.parseInt(parts[1]);
                return experience >= min && experience <= max;
            } catch (NumberFormatException e) {
                return true;
            }
        }
        return true;
    }

    private boolean matchesAgeRange(Integer age, String range) {
        if (age == null) return true;
        String[] parts = range.split("-");
        if (parts.length == 2) {
            try {
                int min = Integer.parseInt(parts[0]);
                int max = Integer.parseInt(parts[1]);
                return age >= min && age <= max;
            } catch (NumberFormatException e) {
                return true;
            }
        }
        return true;
    }

    private boolean matchesSkills(List<String> profileSkills, String searchSkills) {
        if (profileSkills == null || profileSkills.isEmpty()) return true;
        return profileSkills.stream().anyMatch(skill ->
                skill.toLowerCase().contains(searchSkills.toLowerCase()));
    }

    private List<ResponseProfileDto> sortProfileData(List<ResponseProfileDto> profiles,
                                                     String sortBy, String sortOrder) {
        Comparator<ResponseProfileDto> comparator;

        switch (sortBy != null ? sortBy : "name") {
            case "name":
                comparator = Comparator.comparing(ResponseProfileDto::getName,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "role":
                comparator = Comparator.comparing(ResponseProfileDto::getRole,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "experience":
                comparator = Comparator.comparing(ResponseProfileDto::getExperience,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "matchingScore":
            case "matching":
                comparator = Comparator.comparing(ResponseProfileDto::getMatchingScore,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "lastUpdate":
                comparator = Comparator.comparing(ResponseProfileDto::getLastUpdate,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            default: // relevance
                comparator = Comparator.comparing(ResponseProfileDto::getMatchingScore,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
        }

        if ("desc".equals(sortOrder)) {
            profiles.sort(comparator.reversed());
        } else {
            profiles.sort(comparator);
        }

        return profiles;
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
