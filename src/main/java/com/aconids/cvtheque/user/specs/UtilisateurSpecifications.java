package com.aconids.cvtheque.user.specs;

import com.aconids.cvtheque.user.model.Utilisateur;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;

public final class UtilisateurSpecifications {
    private UtilisateurSpecifications() {}

    public static Specification<Utilisateur> inServiceIn(Collection<Long> serviceIds) {
        if (serviceIds == null || serviceIds.isEmpty()) return null;
        return (root, q, cb) -> root.join("service").get("id").in(serviceIds);
    }

    public static Specification<Utilisateur> matriculeContains(String v) {
        if (v == null || v.isBlank()) return null;
        return (root, q, cb) -> cb.like(cb.lower(root.get("matricule")), "%" + v.toLowerCase() + "%");
    }
    public static Specification<Utilisateur> prenomContains(String v) {
        if (v == null || v.isBlank()) return null;
        return (root, q, cb) -> cb.like(cb.lower(root.get("prenom")), "%" + v.toLowerCase() + "%");
    }
    public static Specification<Utilisateur> nomContains(String v) {
        if (v == null || v.isBlank()) return null;
        return (root, q, cb) -> cb.like(cb.lower(root.get("nom")), "%" + v.toLowerCase() + "%");
    }
    public static Specification<Utilisateur> emailContains(String v) {
        if (v == null || v.isBlank()) return null;
        return (root, q, cb) -> cb.like(cb.lower(root.get("email")), "%" + v.toLowerCase() + "%");
    }
    public static Specification<Utilisateur> telephoneContains(String v) {
        if (v == null || v.isBlank()) return null;
        return (root, q, cb) -> cb.like(cb.lower(root.get("telephone")), "%" + v.toLowerCase() + "%");
    }
}
