// ProfilePageResponse.java
package com.aconids.cvtheque.profiles.resources.responses;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.Page;

@Data
@Builder
public class ProfilePageResponse {
    private Page<ResponseProfileDto> profiles;
    private Long totalElements;
    private Integer totalPages;
    private Integer currentPage;
    private Boolean hasNext;
    private Boolean hasPrevious;
}
