package com.aconids.cvtheque.iam.services.interfaces;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface IamService {

    /** Crée un utilisateur côté IAM/SCIM et retourne son id SCIM. */
    String createRemoteUser(String matricule, String prenom, String nom, String email, String telephone);

    /** Recherche l'id SCIM d’un utilisateur par son username (matricule). */
    Optional<String> findUserIdByUsername(String username);

    String extractFirstId(Map json);

    void setAccountDisabled(String username, boolean disabled);

    void setEnabled(String username, boolean enabled);
    /** Recherche l'id SCIM d’un groupe (rôle) par son displayName. */
    Optional<String> findGroupIdByDisplayName(String roleDisplay);

    /** Ajoute un utilisateur à un rôle (groupe SCIM). */
    void addUserToRole(String username, String roleDisplay);

    /** Ajoute l’utilisateur à plusieurs rôles (groupes SCIM). Fail-fast sur la première erreur. */
    void addUserToRoles(String username, List<String> roleDisplays);

    /** Retire l’utilisateur de plusieurs rôles (groupes SCIM). Fail-fast sur la première erreur. */
    void removeUserFromRoles(String username, List<String> roleDisplays);

    List<String> getUserRolesByMatricule(String matricule);

    /** Retire un utilisateur d’un rôle (groupe SCIM). */
    void removeUserFromRole(String username, String roleDisplay);

    /** Supprime un utilisateur côté IAM/SCIM par id. */
    void deleteRemoteUserById(String id);

    public void updateUserAttributes(String username, String prenom, String nom,
                                     String email, String telephone);
}
