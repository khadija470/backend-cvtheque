package com.aconids.cvtheque.iam.services.impl;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.config.SsoProperties;
import com.aconids.cvtheque.iam.dto.RoleDto;
import com.aconids.cvtheque.iam.properties.SecurityManifestPermission;
import com.aconids.cvtheque.iam.properties.SecurityManifestProperties;
import com.aconids.cvtheque.iam.security.PermissionParser;
import com.aconids.cvtheque.iam.services.interfaces.IAuthorizationManagerService;
import com.aconids.cvtheque.iam.services.interfaces.IamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import com.aconids.cvtheque.iam.dto.GetGroupsResponse;
import java.util.stream.Collectors;
/**
 * Service d’admin des rôles basé sur SCIM2 (Users / Groups / Roles).
 * - Idempotence : refuse la création si un groupe du même displayName existe déjà
 * - 2 phases : création Group puis Role (lié au Group) + permissions
 * - Rollback : si phase 2 échoue, on supprime le Group créé pour éviter les orphelins
 * - Permissions : construites à partir du manifest (code → path)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorizationManagerServiceImpl implements IAuthorizationManagerService {

    // Manifest des permissions (codes → path + label)
    private final SecurityManifestProperties securityManifest;

    // RestTemplate déjà configuré (BasicAuth + timeouts + interceptors)
    private final RestTemplate iamRestTemplate;

    // Propriétés SSO (endpoints, appRole, admin, etc.)
    private final SsoProperties props;

    // Service IAM utilitaire (recherche userId par username, etc.)
    private final IamService iamService;

    private final PermissionParser permissionParser;

    // SCIM search schema (utile si on ajoute des recherches)
    @SuppressWarnings("unused")
    private static final String SCIM_SEARCH_SCHEMA = "urn:ietf:params:scim:api:messages:2.0:SearchRequest";

    /* ==========================================================
     * Helpers HTTP
     * ========================================================== */

    /**
     * En-têtes SCIM canoniques.
     * IMPORTANT : même si ton RestTemplate a un interceptor, on force ici
     * l’Accept/Content-Type pour expliciter que ces appels sont SCIM.
     */
    private HttpHeaders scimHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.valueOf("application/scim+json"));
        h.setAccept(List.of(MediaType.valueOf("application/scim+json")));
        return h;
    }

    /** En-têtes JSON standard (si besoin pour des APIs non-SCIM). */
    private HttpHeaders jsonHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.setAccept(List.of(MediaType.APPLICATION_JSON));
        return h;
    }

    /* ==========================================================
     * URLs de base (issues de application.security.sso.rest-services)
     * ========================================================== */

    private String usersUrl()  { return props.getRestServices().get("users"); }   // ex: .../scim2/Users/
    private String groupsUrl() { return props.getRestServices().get("groups"); }  // ex: .../scim2/Groups/
    private String rolesUrl()  { return props.getRestServices().get("roles"); }   // ex: .../scim2/Roles/

    // versions "trim" pour éviter les doubles // quand on concatène /{id}
    private String usersUrlTrim()  { return usersUrl().replaceAll("/+$", ""); }
    private String groupsUrlTrim() { return groupsUrl().replaceAll("/+$", ""); }
    private String rolesUrlTrim()  { return rolesUrl().replaceAll("/+$", ""); }

    /**
     * Extrait l'id SCIM du premier élément d'une réponse (compat 'search' et 'create').
     */
    @SuppressWarnings("rawtypes")
    private String extractFirstId(Map body) {
        if (body == null) return null;
        Object resources = body.get("Resources");
        if (resources instanceof List<?> list && !list.isEmpty()) {
            Object first = list.get(0);
            if (first instanceof Map<?,?> m && m.get("id") != null) return m.get("id").toString();
        }
        Object id = body.get("id");
        return id != null ? id.toString() : null;
    }

    /* ==========================================================
     * API publique
     * ========================================================== */

    /**
     * Crée un rôle :
     *  1) Crée un Group SCIM (displayName = dto.name, membres = admin + users)
     *  2) Crée un Role SCIM lié au Group + permissions (à partir des codes)
     * Rollback : si étape 2 échoue, supprime le Group créé.
     */
    @Transactional
    @Override
    public void createRole(RoleDto dto) {
        // Idempotence : on ne crée pas deux fois le même "rôle" (groupe)
        if (roleExists(dto.name())) {
            throw new DomainException("iam.role.alreadyExists", dto.name());
        }

        String groupId = null;
        try {
            groupId = createGroup(dto);            // 1) Groupe SCIM
            createRoleAndLinkGroup(dto, groupId);  // 2) Role SCIM + lien + permissions
        } catch (DomainException ex) {
            if (groupId != null) {
                try { deleteGroupById(groupId); } catch (Exception ignored) {}
            }
            throw ex;
        } catch (Exception e) {
            if (groupId != null) {
                try { deleteGroupById(groupId); } catch (Exception ignored) {}
            }
            throw new DomainException("iam.role.create.unexpected");
        }
    }

    /**
     * Vérifie si un groupe (displayName) existe déjà → sert d'idempotence.
     */
    @Override
    public boolean roleExists(String roleDisplay) {
        return iamService.findGroupIdByDisplayName(roleDisplay).isPresent();
    }

    /**
     * Supprime un Group par id (utilisée en rollback).
     */
    @Transactional
    @Override
    public void deleteGroupById(String groupId) {
        try {
            iamRestTemplate.delete(groupsUrlTrim() + "/" + groupId);
        } catch (Exception ignored) {}
    }

    @Transactional
    @Override
    public void updateRole(String roleName, String newName) {
        final String oldName = roleName == null ? null : roleName.trim();
        final String targetName = newName == null ? null : newName.trim();
        if (oldName == null || oldName.isEmpty())
            throw new DomainException("iam.role.update.invalidOldName");
        if (targetName == null || targetName.isEmpty())
            throw new DomainException("iam.role.update.invalidNewName");
        if (oldName.equals(targetName)) return;

        final String groupId = iamService.findGroupIdByDisplayName(oldName)
                .orElseThrow(() -> new DomainException("iam.role.notFound", oldName));

        //le nouveau nom ne doit pas déjà exister
        if (roleExists(targetName)) {
            throw new DomainException("iam.role.alreadyExists", targetName);
        }

        //remplacer displayName du Group
        final String url = groupsUrlTrim() + "/" + groupId;

        // style SCIM standard: path + value
        Map<String, Object> op = new LinkedHashMap<>();
        op.put("op", "replace");
        op.put("path", "displayName");
        op.put("value", targetName);

        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:PatchOp"));
        patch.put("Operations", List.of(op));

        try {
            ResponseEntity<Void> res = iamRestTemplate.exchange(
                    url, HttpMethod.PATCH, new HttpEntity<>(patch, scimHeaders()), Void.class
            );

            // WSO2 peut renvoyer 200 OK ou 204 No Content — on accepte tout 2xx
            if (res == null || !res.getStatusCode().is2xxSuccessful()) {
                throw new DomainException("iam.role.update.failed");
            }
        } catch (Exception e) {
            throw new DomainException("iam.role.update.failed");
        }

    }


    /* ==========================================================
     * Implémentation
     * ========================================================== */

    /**
     * Mappe usernames → userIds via IAM (SCIM).
     * Lève DomainException si un username n'existe pas.
     */
    private Map<String,String> findUsersIds(List<String> usernames) {
        if (usernames == null || usernames.isEmpty()) return Map.of();
        Map<String,String> out = new LinkedHashMap<>();
        for (String u : usernames) {
            String id = iamService.findUserIdByUsername(u).orElseThrow(
                    () -> new DomainException("iam.user.notFound", u));
            out.put(u, id);
        }
        return out;
    }

    /**
     * Construit la liste des permissions SCIM à partir des codes du manifest.
     * Exemple sortie : /permission/applications/{appRole}/administration/roles/CVT-06 Ajouter
     * (le code est injecté dans la feuille pour rester traçable côté WSO2)
     */
    private List<String> buildPermissionPaths(List<String> codes) {
        if (codes == null || codes.isEmpty()) return List.of();
        String prefix = "/permission/applications/" + props.getApplicationRole();

        List<String> out = new ArrayList<>();
        for (String code : codes) {
            SecurityManifestPermission p = securityManifest.getPermissions().get(code);
            if (p == null) continue; // code inconnu → ignoré (ou choisis de throw si tu préfères)
            String path = p.getPath();   // ex: administration/utilisateurs/ajouter
            int last = path.lastIndexOf('/');
            if (last == -1) {
                path = code + " " + path;
            } else {
                String before = path.substring(0, last + 1);
                String leaf   = path.substring(last + 1);
                path = before + code + " " + leaf;
            }
            out.add(prefix + "/" + path);
        }
        return out.stream().distinct().toList();
    }

    /**
     * Étape 1 : créer le Group SCIM (rôle “fonctionnel”)
     * - displayName = dto.name()
     * - membres : admin IAM (si configuré) + users fournis
     */
    private String createGroup(RoleDto dto) {
        String url = groupsUrlTrim();

        List<Map<String,String>> members = new ArrayList<>();

        // 1) Ajouter l’administrateur IAM comme membre par défaut (si configuré)
        //    → props.iamPrincipalAdmin = libellé "display" ; props.defaultAdminId = id SCIM
        if (props.getDefaultAdminId() != null && !props.getDefaultAdminId().isBlank()) {
            String display = (props.getIamPrincipalAdmin() == null || props.getIamPrincipalAdmin().isBlank())
                    ? "admin" : props.getIamPrincipalAdmin();
            members.add(Map.of("display", display, "value", props.getDefaultAdminId()));
        }

        // 2) Ajouter les utilisateurs fournis (username -> id)
        Map<String,String> ids = findUsersIds(dto.users());
        for (var e : ids.entrySet()) {
            members.add(Map.of("display", e.getKey(), "value", e.getValue()));
        }

        Map<String,Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of("urn:ietf:params:scim:schemas:core:2.0:Group"));
        body.put("displayName", dto.name());
        if (!members.isEmpty()) body.put("members", members);

        // IMPORTANT : SCIM → application/scim+json
        ResponseEntity<Map> res = iamRestTemplate.postForEntity(
                url, new HttpEntity<>(body, scimHeaders()), Map.class);

        if (res.getStatusCode() != HttpStatus.CREATED) {
            throw new DomainException("iam.group.create.failed");
        }
        String id = extractFirstId(res.getBody());
        if (id == null) throw new DomainException("iam.group.create.missingId");
        return id;
    }

    /**
     * Étape 2 : créer le Role SCIM, le lier au Group, et lui donner des permissions.
     * - groups : référence le groupId créé en étape 1
     * - permissions : chemins SCIM complets construits depuis les codes manifest
     * - (optionnel) users : on peut aussi y rattacher l’admin directement
     */
    private String createRoleAndLinkGroup(RoleDto dto, String groupId) {
        String url = rolesUrlTrim();

        // Lier le groupe créé
        List<Map<String,String>> groups = List.of(Map.of("value", groupId));

        // Permissions à partir des codes
        List<String> permPaths = buildPermissionPaths(dto.permissions());

        Map<String,Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of("urn:ietf:params:scim:schemas:extension:2.0:Role"));
        body.put("displayName", "internal_role_" + UUID.randomUUID().toString().substring(0,8));
        body.put("groups", groups);

        // (Optionnel) rattacher aussi l’admin au rôle directement (en plus d’être membre du group)
        if (props.getDefaultAdminId() != null && !props.getDefaultAdminId().isBlank()) {
            body.put("users", List.of(Map.of("value", props.getDefaultAdminId())));
        }

        if (!permPaths.isEmpty()) body.put("permissions", permPaths);

        // IMPORTANT : SCIM → application/scim+json
        ResponseEntity<Map> res = iamRestTemplate.postForEntity(
                url, new HttpEntity<>(body, scimHeaders()), Map.class);

        if (res.getStatusCode() != HttpStatus.CREATED) {
            throw new DomainException("iam.role.create.failed");
        }
        String id = extractFirstId(res.getBody());
        if (id == null) throw new DomainException("iam.role.create.missingId");
        return id;
    }
    @Transactional
    @Override
    public void deleteRole(String roleName) {
        final String display = (roleName == null) ? null : roleName.trim();
        if (display == null || display.isEmpty()) {
            throw new DomainException("iam.role.delete.invalidName");
        }

        //récupérer le groupId depuis le displayName
        final String groupId = iamService.findGroupIdByDisplayName(display)
                .orElseThrow(() -> new DomainException("iam.role.notFound", display));

        // 2) tenter de retrouver le Role SCIM associé à ce groupe
        final Optional<String> roleIdOpt = findRoleIdByGroupId(groupId);

        // 3) supprimer d'abord le Role (si trouvé)
        roleIdOpt.ifPresent(roleId -> {
            final String roleUrl = rolesUrlTrim() + "/" + roleId;
            try {
                ResponseEntity<Void> resp = iamRestTemplate.exchange(
                        roleUrl, HttpMethod.DELETE, new HttpEntity<>(scimHeaders()), Void.class);
                // WSO2 peut renvoyer 204 No Content ou 200 OK selon version — on accepte tout 2xx
                if (resp == null || !resp.getStatusCode().is2xxSuccessful()) {
                    throw new DomainException("iam.role.delete.roleFailed");
                }
            } catch (Exception e) {
                throw new DomainException("iam.role.delete.roleFailed");
            }
        });

        //supprimer le Group
        final String groupUrl = groupsUrlTrim() + "/" + groupId;
        try {
            ResponseEntity<Void> resp = iamRestTemplate.exchange(
                    groupUrl, HttpMethod.DELETE, new HttpEntity<>(scimHeaders()), Void.class);
            if (resp == null || !resp.getStatusCode().is2xxSuccessful()) {
                throw new DomainException("iam.role.delete.groupFailed");
            }
        } catch (Exception e) {
            throw new DomainException("iam.role.delete.groupFailed");
        }
    }

    @Override
    public List<String> getAllRoles() {
        String url = props.getRestServices().get("groups");

        ResponseEntity<GetGroupsResponse> responseEntity =
                iamRestTemplate.getForEntity(url, GetGroupsResponse.class);

        GetGroupsResponse getGroupsResponse = responseEntity.getBody();

        if (getGroupsResponse == null
                || getGroupsResponse.Resources == null
                || getGroupsResponse.Resources.isEmpty()) {
            return new ArrayList<>();
        }

        return getGroupsResponse.Resources.stream()
                .map(GetGroupsResponse.Group::getDisplayName)
                .collect(Collectors.toList());
    }

    @Override
    public void assignPermissionsRole(String roleDisplayName, List<String> codes) {
        final String display = (roleDisplayName == null) ? null : roleDisplayName.trim();
        if (display == null || display.isEmpty()) {
            throw new DomainException("iam.role.permissions.invalidName");
        }

        final String groupId = iamService.findGroupIdByDisplayName(display)
                .orElseThrow(() -> new DomainException("iam.role.notFound", display));
        final String roleId = findRoleIdByGroupId(groupId)
                .orElseThrow(() -> new DomainException("iam.role.roleId.notFound", display));
        final List<String> permissionPaths = buildPermissionPaths(codes == null ? List.of() : codes);
        final String url = rolesUrlTrim() + "/" + roleId;
        Map<String, Object> op = new LinkedHashMap<>();
        op.put("op", "replace");
        op.put("path", "permissions");
        op.put("value", permissionPaths);

        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:PatchOp"));
        patch.put("Operations", List.of(op));

        try {
            ResponseEntity<Void> res = iamRestTemplate.exchange(
                    url, HttpMethod.PATCH, new HttpEntity<>(patch, scimHeaders()), Void.class
            );
            if (res == null || !res.getStatusCode().is2xxSuccessful()) {
                throw new DomainException("iam.role.permissions.update.failed");
            }
        } catch (Exception e) {
            throw new DomainException("iam.role.permissions.update.failed");
        }
    }

    @Override
    public List<String> searchRoles(String keyword) {
        return getAllRoles().stream()
                .filter(name -> name != null && name.trim().contains(keyword))
                .collect(Collectors.toList());
    }

    @Override
    public void fetchRolePermissions(Map<String, Object> buffer, String groupDisplayName, List<String> codeMemory) {
        // 1) retrouver le Group par displayName
        Map groupRaw = getGroupByDisplayNameRaw(groupDisplayName);
        if (groupRaw == null) return;

        // 2) extraire le roleId lié au group
        String roleId = extractDefaultRoleIdFromGroupRaw(groupRaw);
        if (roleId == null) return;

        // 3) récupérer les permissions du rôle
        List<String> perms = getRolePermissionsByIdRaw(roleId);
        if (perms.isEmpty()) return;

        // 4) parser uniquement celles de l'appli courante
        String prefix = "/permission/applications/" + props.getApplicationRole();
        for (String p : perms) {
            if (p != null && p.startsWith(prefix)) {
                String path = p.replaceFirst(prefix, ""); // ex: /administration/roles/CVT-06 Ajouter
                // construit l’arbre (PermissionParser va éclater le path en arborescence + mémoriser les codes)
                permissionParser.parse(buffer, path, codeMemory);
            }
        }
    }

    @Override
    public Map<String, Object> getTreeRolePermissions(String roleDisplayName) {
        if (roleDisplayName == null || roleDisplayName.isBlank()) {
            throw new DomainException("iam.role.permissions.invalidName");
        }
        // Vérifier que le groupe (rôle) existe pour renvoyer 404 proprement
        if (!roleExists(roleDisplayName)) {
            throw new DomainException("iam.role.notFound", roleDisplayName);
        }

        Map<String, Object> tree = new LinkedHashMap<>();
        List<String> codeMemory = new ArrayList<>();
        // Remplit l’arbre 'tree' avec les permissions du rôle (via manifest + parser)
        fetchRolePermissions(tree, roleDisplayName, codeMemory);
        return tree;
    }


    @SuppressWarnings("rawtypes")
    private Map getGroupByDisplayNameRaw(String displayName) {
        String url = groupsUrlTrim() + "/.search";
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:SearchRequest"));
        body.put("startIndex", 1);
        body.put("count", 1);
        body.put("domain", "PRIMARY");
        body.put("filter", "displayName eq \"" + displayName + "\"");

        ResponseEntity<Map> res = iamRestTemplate.postForEntity(
                url, new HttpEntity<>(body, scimHeaders()), Map.class);
        Map r = res.getBody();
        if (r == null) return null;
        Object resources = r.get("Resources");
        if (resources instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?,?> m) {
            return (Map) m;
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private String extractDefaultRoleIdFromGroupRaw(Map groupRaw) {
        if (groupRaw == null) return null;
        Object roles = groupRaw.get("roles");
        if (roles instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?,?> m) {
            Object v = m.get("value");
            return v != null ? v.toString() : null;
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private List<String> getRolePermissionsByIdRaw(String roleId) {
        if (roleId == null) return List.of();
        String url = rolesUrlTrim() + "/" + roleId;
        ResponseEntity<Map> res = iamRestTemplate.getForEntity(url, Map.class);
        Map body = res.getBody();
        if (body == null) return List.of();
        Object perms = body.get("permissions");
        if (perms instanceof List<?> list) {
            List<String> out = new ArrayList<>();
            for (Object o : list) if (o != null) out.add(o.toString());
            return out;
        }
        return List.of();
    }


    /**
     * Recherche d’un Role SCIM lié à un groupId :
     * - On utilise SCIM .search sur /scim2/Roles/.search avec un filtre standard :
     *   groups.value eq "<groupId>"
     * - Retourne le premier role trouvé (on suppose 1↔1)
     */
    @SuppressWarnings("rawtypes")
    private Optional<String> findRoleIdByGroupId(String groupId) {
        final String url = rolesUrlTrim() + "/.search";
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:SearchRequest"));
        body.put("startIndex", 1);
        body.put("count", 1);
        // Filtre SCIM : la plupart des implémentations WSO2 acceptent "groups.value eq \"<id>\""
        body.put("filter", "groups.value eq \"" + groupId + "\"");

        try {
            ResponseEntity<Map> res = iamRestTemplate.postForEntity(
                    url, new HttpEntity<>(body, scimHeaders()), Map.class);
            if (res.getStatusCode().is2xxSuccessful()) {
                String id = extractFirstId(res.getBody());
                return Optional.ofNullable(id);
            }
        } catch (Exception ignore) {}
        return Optional.empty();
    }

}