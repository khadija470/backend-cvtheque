// ProfileSearchRequest.java (optionnel pour les requêtes POST complexes)
package com.aconids.cvtheque.profiles.resources.requests;
import lombok.Data;

@Data
public class ProfileSearchRequest {
    private String search;
    private String department;
    private String experience;
    private String location;
    private String education;
    private String age;
    private String skills;
    private String role;
    private String sortBy = "relevance";
    private String sortOrder = "desc";
    private Integer page = 0;
    private Integer size = 6;
}