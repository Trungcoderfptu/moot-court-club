package com.mootcourtclub.web.dto.portal;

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
public class ExecutiveMemberResponse {

    private Integer id;
    private String fullName;
    private String roleTitle;
    private String term;
    private String avatarUrl;
    private String bio;
    private String initials;
}
