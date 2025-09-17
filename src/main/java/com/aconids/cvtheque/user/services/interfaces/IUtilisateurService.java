package com.aconids.cvtheque.user.services.interfaces;

import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.profiles.resources.responses.ProfilePageResponse;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;

public interface IUtilisateurService {
    ResponseUtilisateurDto create(RequestUtilisateurDto dto);
    Page<ResponseUtilisateurDto> listAll(int page, int size);

    // Méthode corrigée avec un seul paramètre sortOrder au lieu de deux sortBy
    ProfilePageResponse filterProfiles(@Min(0) int page, @Min(1) int size, String search,
                                       String department, String experience, String location,
                                       String education, String age, String skills, String role,
                                       String sortBy, String sortOrder);
}
