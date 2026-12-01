package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.DashboardStatsResponse;
import com.mootcourtclub.web.service.admin.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private static final String VIEW_DASHBOARD = "admin/dashboard";

    private final DashboardService dashboardService;

    @GetMapping
    public String dashboard(Model model) {
        DashboardStatsResponse stats = dashboardService.getDashboardStats();
        model.addAttribute("dashboardStats", stats);
        return VIEW_DASHBOARD;
    }

    @GetMapping("/dashboard")
    public String redirectDashboard() {
        return "redirect:/admin";
    }
}
