package com.aconids.cvtheque.iam.security;

import com.aconids.cvtheque.iam.properties.SecurityManifestPermission;
import com.aconids.cvtheque.iam.properties.SecurityManifestProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Construit une arborescence de permissions à partir d'un "path" SCIM
 * (ex: "/administration/roles/CVT-06 Ajouter") en utilisant le manifest applicatif
 * (codes -> {path, name}).
 *
 * Usage typique:
 *   Map<String,Object> tree = new HashMap<>();
 *   List<String> memo = new ArrayList<>();
 *   parser.parse(tree, "/administration/roles/CVT-06 Ajouter", memo);
 *
 * Résultat (exemple) dans tree:
 *   "Administration" -> {
 *     "Rôles" -> {
 *        "CVT-06" -> "Ajouter"
 *     }
 *   }
 *
 * Notes:
 * - On évite les doublons grâce à codeMemory.
 * - Si le path ne contient pas de code (CVT-xx), on ajoute toutes les permissions
 *   du manifest dont le path commence par ce préfixe.
 */
public class PermissionParser {

    private static final Logger log = LoggerFactory.getLogger(PermissionParser.class);

    private final SecurityManifestProperties manifest;

    public PermissionParser(SecurityManifestProperties manifest) {
        this.manifest = Objects.requireNonNull(manifest, "manifest is required");
    }

    /** Regex du code permission, ex: "CVT-12" si permission-prefix-identifier = "CVT" */
    private Pattern codePattern() {
        String prefix = Pattern.quote(manifest.getPermissionPrefixIdentifier());
        return Pattern.compile(prefix + "-\\d+");
    }

    /** Indique si une chaîne est un code permission valide selon le manifest. */
    public boolean isPermissionCode(String code) {
        if (code == null) return false;
        String[] split = code.split("-");
        return split.length == 2
                && split[0].equals(manifest.getPermissionPrefixIdentifier())
                && split[1].matches("\\d+");
    }

    /**
     * Extrait le code (ex: "CVT-12") d'un path (ex: "/admin/users/CVT-12 Ajouter").
     * Retourne null si aucun code trouvé.
     */
    public String extractPermissionCodeFromPath(String path) {
        if (path == null) return null;
        Matcher m = codePattern().matcher(path);
        return m.find() ? m.group() : null;
    }

    /**
     * Point d'entrée: parse un path (avec ou sans code explicite) et alimente l'arbre 'permissions'.
     * @param permissions  map racine à remplir (arborescence)
     * @param path         ex: "/administration/utilisateurs/CVT-01 Ajouter" (ou simplement "/administration")
     * @param codeMemory   liste mémoire pour éviter les doublons de codes
     */
    @SuppressWarnings("unchecked")
    public void parse(Map<String, Object> permissions, String path, List<String> codeMemory) {
        if (permissions == null) throw new IllegalArgumentException("permissions map is required");
        if (path == null) return;
        if (codeMemory == null) codeMemory = new ArrayList<>();

        // normaliser
        if (path.startsWith("/")) path = path.substring(1);

        String permissionCode = extractPermissionCodeFromPath(path);

        if (permissionCode == null) {
            // Le path est un dossier (groupe de permissions). On ajoute TOUTES les permissions du manifest
            // dont le "path" commence par ce préfixe.
            String prefix = path; // ex: "administration/utilisateurs"
            for (Map.Entry<String, SecurityManifestPermission> e : manifest.getPermissions().entrySet()) {
                String code = e.getKey();
                SecurityManifestPermission p = e.getValue();
                if (p == null || p.getPath() == null) continue;
                if (p.getPath().startsWith(prefix)) {
                    updateBuffer(permissions, code, p, codeMemory);
                }
            }
        } else {
            // Le path contient un code => on l'ajoute si référencé dans le manifest
            SecurityManifestPermission p = manifest.getPermissions().get(permissionCode);
            if (p == null) {
                log.warn("Code permission {} introuvable dans le manifest. Ignoré.", permissionCode);
                return;
            }
            updateBuffer(permissions, permissionCode, p, codeMemory);
        }
    }

    /**
     * Met à jour l'arbre 'permissions' selon le 'name' défini dans le manifest.
     * Le 'name' est l'intitulé hiérarchique (ex: "Administration/Utilisateurs/Ajouter").
     * On crée les nœuds intermédiaires si besoin, puis on place le code en feuille.
     *
     * Exemple :
     *   name = "Administration/Utilisateurs/Ajouter"
     *   -> permissions["Administration"]["Utilisateurs"]["CVT-01"] = "Ajouter"
     */
    @SuppressWarnings("unchecked")
    public void updateBuffer(Map<String, Object> permissions,
                             String permissionCode,
                             SecurityManifestPermission permission,
                             List<String> codeMemory) {
        if (!isPermissionCode(permissionCode)) {
            log.warn("Code permission invalide: {}", permissionCode);
            return;
        }
        if (codeMemory != null && codeMemory.contains(permissionCode)) {
            // déjà traité -> on ignore
            log.debug("Code {} déjà appliqué, on ignore.", permissionCode);
            return;
        }
        if (codeMemory != null) codeMemory.add(permissionCode);

        String name = permission.getName(); // ex: "Administration/Utilisateurs/Ajouter"
        if (name == null || name.isBlank()) {
            // fallback: si pas de name, on met le code à la racine
            permissions.put(permissionCode, permissionCode);
            return;
        }

        String[] split = name.split("/");
        Map<String, Object> cursor = permissions;

        if (split.length == 1) {
            // pas d'arborescence, feuille directe
            cursor.put(permissionCode, split[0]);
            return;
        }

        // créer/progresser dans les dossiers
        for (int i = 0; i < split.length - 1; i++) {
            String key = split[i];
            Object existing = cursor.get(key);
            if (!(existing instanceof Map)) {
                Map<String, Object> child = new LinkedHashMap<>();
                cursor.put(key, child);
                cursor = child;
            } else {
                cursor = (Map<String, Object>) existing;
            }
        }

        // feuille: code -> libellé de la feuille (dernier segment du name)
        cursor.put(permissionCode, split[split.length - 1]);
    }

    /**
     * Si jamais tu veux extraire l'application cible depuis un chemin SCIM complet.
     * ex: "/permission/applications/cvtheque/administration/..." -> "cvtheque"
     */
    public String extractApplicationFromPermissionPath(String permissionPath) {
        if (permissionPath == null) return null;
        Matcher m = Pattern.compile("^/permission/applications/([^/]+)").matcher(permissionPath);
        return m.find() ? m.group(1) : null;
    }
}
