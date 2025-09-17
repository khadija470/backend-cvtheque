package com.aconids.cvtheque.user.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.cv.mappers.UtilisateurMapper;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aconids.cvtheque.profiles.resources.responses.ProfilePageResponse;
import com.aconids.cvtheque.profiles.resources.responses.ResponseProfileDto;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UtilisateurServiceImpl implements IUtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurMapper mapper;

    @Override
    @Transactional
    public ResponseUtilisateurDto create(RequestUtilisateurDto dto) {
        if (utilisateurRepository.existsByEmail(dto.email())) {
            throw new DomainException("utilisateur.email.duplicate");
        }
        Utilisateur entity = mapper.toEntity(dto);
        entity = utilisateurRepository.save(entity);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseUtilisateurDto> listAll(int page, int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.max(1, size),
                Sort.by("nom").ascending().and(Sort.by("prenom").ascending()));
        return utilisateurRepository.findAll(pageable).map(mapper::toResponse);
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
}
