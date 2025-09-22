package com.aconids.cvtheque.user.services.interfaces;

import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurUpdateDto;
import com.aconids.cvtheque.user.resources.requests.UserSearchRequest;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import jakarta.validation.constraints.Min;
import com.aconids.cvtheque.profiles.resources.responses.ProfilePageResponse;
public interface IUtilisateurService {
    ResponseUtilisateurDto createUser(RequestUtilisateurDto dto);

    void activateOrdeactivate(String matricule,boolean enabled);

    public ResponseUtilisateurDto update(RequestUtilisateurUpdateDto dto);
    // Méthode corrigée avec un seul paramètre sortOrder au lieu de deux sortBy
    ProfilePageResponse filterProfiles(@Min(0) int page, @Min(1) int size, String search,
                                       String department, String experience, String location,
                                       String education, String age, String skills, String role,
                                       String sortBy, String sortOrder);

    Page<ResponseUtilisateurDto> search(UserSearchRequest req);

}
