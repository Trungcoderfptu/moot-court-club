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
public class BannerResponse {

    private Integer id;
    private String title;
    private String subtitle;
    private String imageUrl;
    private String targetUrl;
}
