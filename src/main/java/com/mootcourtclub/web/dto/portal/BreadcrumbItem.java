package com.mootcourtclub.web.dto.portal;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Một cấp của breadcrumb. url null thì chỉ hiện chữ.
 */
@Getter
@AllArgsConstructor
public class BreadcrumbItem {

    private final String title;
    private final String url;
}
