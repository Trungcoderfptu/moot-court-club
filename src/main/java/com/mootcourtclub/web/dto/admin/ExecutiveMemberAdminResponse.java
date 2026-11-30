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
public class ExecutiveMemberAdminResponse {

    private Integer id;
    private String fullName;
    private String roleTitle;
    private String term;
    private String avatarUrl;
    private String bio;
    private Integer displayOrder;
    private Boolean isActive;
}
