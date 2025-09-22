package com.aconids.cvtheque.user.resources.requests;
public record UserSearchRequest(
        Long   serviceId,
        String matricule,
        String prenom,
        String nom,
        String email,
        String telephone,
        Integer page,
        Integer size,
        String sort         // ex: "nom,asc,prenom,asc" ; défaut "nom,asc,prenom,asc"
) {}