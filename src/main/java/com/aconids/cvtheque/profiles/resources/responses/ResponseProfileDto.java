// ResponseProfileDto.java
package com.aconids.cvtheque.profiles.resources.responses;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class ResponseProfileDto {
    private Long id;
    private String matricule;
    private String name;
    private String role;
    private String department;
    private Integer experience;
    private String education;
    private String location;
    private Integer age;
    private List<String> skills;
    private String avatar;
    private Integer matchingScore;
    private String email;
    private String phone;
    private List<Position> positions;
    private List<Nomination> nominations;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastUpdate;

    @Data
    @Builder
    public static class Position {
        private String title;
        private String period;
        private String duration;
    }

    @Data
    @Builder
    public static class Nomination {
        private String title;
        private String year;
    }
}