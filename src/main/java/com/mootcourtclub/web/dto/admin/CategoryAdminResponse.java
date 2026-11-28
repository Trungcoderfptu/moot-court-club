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
public class CategoryAdminResponse {

    private Integer id;
    private String name;
    private String slug;
    private String description;
    private Integer displayOrder;
}
