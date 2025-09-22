package com.aconids.cvtheque.iam.services.impl;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.config.SsoProperties;
import com.aconids.cvtheque.iam.services.interfaces.IamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.*;
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IamServiceImpl implements IamService {

    private final RestTemplate iamRestTemplate; // Bean configuré (Basic Auth, timeouts…)
    private final SsoProperties props;// mapping code -> path
    private static final String SCIM_SEARCH_SCHEMA = "urn:ietf:params:scim:api:messages:2.0:SearchRequest";

    /* ---------------- Helpers ---------------- */

    private HttpHeaders scimHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.valueOf("application/scim+json")); // canonique
        h.setAccept(List.of(MediaType.APPLICATION_JSON));
        return h;
    }

    private String usersUrl()  { return props.getRestServices().get("users"); }  // …/scim2/Users
    private String groupsUrl() { return props.getRestServices().get("groups"); } // …/scim2/Groups

    @Override
    public String extractFirstId(Map json) {
        if (json == null) return null;
        Object resources = json.get("Resources");
        if (resources instanceof List<?> list && !list.isEmpty()) {
            Object first = list.get(0);
            if (first instanceof Map<?,?> m && m.get("id") != null) return m.get("id").toString();
        }
        Object id = json.get("id");
        return id != null ? id.toString() : null;
    }

    /* ---------------- API ---------------- */

    @Override
    @Transactional
    public String createRemoteUser(String matricule, String prenom, String nom, String email, String telephone) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of("urn:ietf:params:scim:schemas:core:2.0:User",
                "urn:ietf:params:scim:schemas:extension:enterprise:2.0:User"));
        body.put("userName", matricule);
        body.put("password", "password");
        body.put("name", Map.of("givenName", prenom, "familyName", nom));
        // format SCIM canonique (objets {value: ...})
        body.put("emails", List.of(Map.of("value", email)));
        body.put("phoneNumbers", List.of(Map.of("value", telephone)));
        body.put("urn:ietf:params:scim:schemas:extension:enterprise:2.0:User",
                Map.of("askPassword", "true", "department", "CVTHEQUE"));

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, scimHeaders());
        try {
            ResponseEntity<Map> res = iamRestTemplate.postForEntity(usersUrl(), req, Map.class);
            if (res.getStatusCode() != HttpStatus.CREATED) {
                throw new DomainException("iam.user.create.failed");
            }
            Object id = res.getBody() != null ? res.getBody().get("id") : null;
            if (id == null) throw new DomainException("iam.user.create.missingId");
            return id.toString();
        } catch (HttpClientErrorException e) {
            throw new DomainException("iam.user.create.failed", e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new DomainException("iam.user.create.failed");
        }
    }

    @Override
    public Optional<String> findUserIdByUsername(String username) {
        String url = usersUrl() + ".search";
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:SearchRequest"));
        body.put("startIndex", 1);
        body.put("count", 1);
        body.put("filter", "userName eq \"" + username + "\"");

        HttpEntity<Map<String,Object>> req = new HttpEntity<>(body, scimHeaders());
        try {
            ResponseEntity<Map> res = iamRestTemplate.postForEntity(url, req, Map.class);
            return Optional.ofNullable(extractFirstId(res.getBody()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void setAccountDisabled(String username, boolean disabled) {
        String userId = findUserIdByUsername(username)
                .orElseThrow(() -> new DomainException("iam.user.notFound", username));

        String url = usersUrl() + "/" + userId;

        // SCIM Patch: replace sur l’extension enterprise -> accountDisabled
        Map<String, Object> enterprise = new LinkedHashMap<>();
        enterprise.put("accountDisabled", disabled);

        Map<String, Object> value = new LinkedHashMap<>();
        value.put("urn:ietf:params:scim:schemas:extension:enterprise:2.0:User", enterprise);

        Map<String, Object> op = new LinkedHashMap<>();
        op.put("op", "replace");
        op.put("value", value);

        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:PatchOp"));
        patch.put("Operations", List.of(op));

        try {
            iamRestTemplate.exchange(
                    url, HttpMethod.PATCH, new HttpEntity<>(patch, scimHeaders()), Void.class
            );
        } catch (HttpClientErrorException e) {
            throw new DomainException("iam.user.status.update.failed", e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new DomainException("iam.user.status.update.failed");
        }
    }

    @Override
    public void setEnabled(String username, boolean enabled) {
        setAccountDisabled(username, !enabled);
    }


    @Override
    public Optional<String> findGroupIdByDisplayName(String roleDisplay) {
        String url = groupsUrl() + ".search";

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("schemas", List.of(SCIM_SEARCH_SCHEMA));
        body.put("startIndex", 1);
        body.put("count", 1);
        body.put("domain", "PRIMARY");
        body.put("filter", "displayName eq \"" + roleDisplay + "\"");

        try {
            ResponseEntity<Map> res = iamRestTemplate.postForEntity(
                    url, new HttpEntity<>(body, scimHeaders()), Map.class
            );
            return Optional.ofNullable(extractFirstId(res.getBody()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public void addUserToRole(String username, String roleDisplay) {
        String groupId = findGroupIdByDisplayName(roleDisplay)
                .orElseThrow(() -> new DomainException("iam.role.notFound", roleDisplay));

        String userId = findUserIdByUsername(username)
                .orElseThrow(() -> new DomainException("iam.user.notFound", username));

        String patchUrl = groupsUrl() + "/" + groupId;

        Map<String, Object> operation = new LinkedHashMap<>();
        operation.put("op", "add");
        operation.put("value", Map.of(
                "members", List.of(Map.of("display", username, "value", userId))
        ));

        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:PatchOp"));
        patch.put("Operations", List.of(operation));

        try {
            iamRestTemplate.exchange(
                    patchUrl,
                    HttpMethod.PATCH,
                    new HttpEntity<>(patch, scimHeaders()),
                    Void.class
            );
        } catch (HttpClientErrorException e) {
            throw new DomainException("iam.role.assign.failed", e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new DomainException("iam.role.assign.failed");
        }
    }

    @Override
    @Transactional
    public void addUserToRoles(String username, List<String> roleDisplays) {
        if (roleDisplays == null || roleDisplays.isEmpty()) {
            throw new DomainException("iam.role.list.empty");
        }
        for (String role : roleDisplays) {
            if (role == null || role.isBlank()) {
                throw new DomainException("iam.role.invalidName");
            }
            addUserToRole(username, role);
        }
    }

    @Override
    @Transactional
    public void removeUserFromRoles(String username, List<String> roleDisplays) {
        if (roleDisplays == null || roleDisplays.isEmpty()) {
            throw new DomainException("iam.role.list.empty");
        }
        for (String role : roleDisplays) {
            if (role == null || role.isBlank()) {
                throw new DomainException("iam.role.invalidName");
            }
            removeUserFromRole(username, role);
        }
    }

    @Override
    public List<String> getUserRolesByMatricule(String matricule) {
        String userId = findUserIdByUsername(matricule)
                .orElseThrow(() -> new DomainException("iam.user.notFound", matricule));
        // Appel ciblé : ne récupérer que "groups"
        String url = usersUrl().replaceAll("/+$", "") + "/" + userId + "?attributes=groups";

        try {
            ResponseEntity<Map> res = iamRestTemplate.getForEntity(url, Map.class);
            Map body = res.getBody();
            if (body == null) return List.of();

            Object groups = body.get("groups");
            List<String> out = new ArrayList<>();
            if (groups instanceof List<?> list) {
                for (Object o : list) {
                    if (o instanceof Map<?, ?> m) {
                        Object display = m.get("display");
                        if (display != null) out.add(display.toString());
                    } else if (o instanceof String s) {
                        out.add(s);
                    }
                }
            }
            return out;
        } catch (Exception e) {
            throw new DomainException("iam.user.roles.fetch.failed");
        }
    }

    @Override
    @Transactional
    public void removeUserFromRole(String username, String roleDisplay) {
        String groupId = findGroupIdByDisplayName(roleDisplay)
                .orElseThrow(() -> new DomainException("iam.role.notFound", roleDisplay));

        String userId = findUserIdByUsername(username)
                .orElseThrow(() -> new DomainException("iam.user.notFound", username));

        String patchUrl = groupsUrl() + "/" + groupId;

        Map<String, Object> operation = new LinkedHashMap<>();
        operation.put("op", "remove");
        operation.put("path", "members[value eq \"" + userId + "\"]");

        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:PatchOp"));
        patch.put("Operations", List.of(operation));

        try {
            iamRestTemplate.exchange(
                    patchUrl,
                    HttpMethod.PATCH,
                    new HttpEntity<>(patch, scimHeaders()),
                    Void.class
            );
        } catch (HttpClientErrorException e) {
            throw new DomainException("iam.role.remove.failed", e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new DomainException("iam.role.remove.failed");
        }
    }

    @Override
    @Transactional
    public void deleteRemoteUserById(String id) {
        try {
            iamRestTemplate.delete(usersUrl() + "/" + id);
        } catch (Exception ignored) {}
    }

    @Override
    public void updateUserAttributes(String username, String prenom, String nom,
                                     String email, String telephone) {
        String userId = findUserIdByUsername(username)
                .orElseThrow(() -> new DomainException("iam.user.notFound", username));

        String url = usersUrl() + "/" + userId;

        Map<String, Object> name = Map.of("givenName", prenom, "familyName", nom);

        Map<String, Object> op = new LinkedHashMap<>();
        op.put("op", "replace");
        op.put("value", Map.of(
                "name", name,
                "emails", List.of(Map.of("value", email)),
                "phoneNumbers", List.of(Map.of("value", telephone))
        ));

        Map<String, Object> patch = new LinkedHashMap<>();
        patch.put("schemas", List.of("urn:ietf:params:scim:api:messages:2.0:PatchOp"));
        patch.put("Operations", List.of(op));

        try {
            iamRestTemplate.exchange(url, HttpMethod.PATCH,
                    new HttpEntity<>(patch, scimHeaders()), Void.class);
        } catch (HttpClientErrorException e) {
            throw new DomainException("iam.user.update.failed", e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new DomainException("iam.user.update.failed");
        }
    }
}