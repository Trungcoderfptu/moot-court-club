package com.mootcourtclub.web.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AchievementAdminResponse {

    private Integer id;
    private String title;
    private String achievedYear;
    private String description;
    private String imageUrl;
    private Integer displayOrder;
}
