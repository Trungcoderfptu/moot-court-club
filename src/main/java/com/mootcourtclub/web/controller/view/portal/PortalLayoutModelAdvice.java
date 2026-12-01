package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Controller advice that automatically binds common club information
 * to the Model for all portal view controllers.
 */
@ControllerAdvice(basePackages = "com.mootcourtclub.web.controller.view.portal")
@RequiredArgsConstructor
public class PortalLayoutModelAdvice {

    private final ObjectProvider<ClubInfoService> clubInfoServiceProvider;

    /**
     * Populates general club information into the model under the attribute "clubInfo".
     *
     * @return unified club information response, or null if service is not available
     */
    @ModelAttribute("clubInfo")
    public ClubInfoResponse populateClubInfo() {
        ClubInfoService clubInfoService = clubInfoServiceProvider.getIfAvailable();
        return clubInfoService != null ? clubInfoService.getClubInfo() : null;
    }
}
