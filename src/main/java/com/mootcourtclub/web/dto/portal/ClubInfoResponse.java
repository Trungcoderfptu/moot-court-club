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
public class ClubInfoResponse {

    private String clubName;
    private String schoolName;
    private String slogan;
    private String clubShortIntro;
    private String aboutUsHtml;
    private String contactEmail;
    private String contactFacebook;
    private String contactAddress;
}
