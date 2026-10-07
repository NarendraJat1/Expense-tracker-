package com.expensetracker.controller;

import com.expensetracker.config.AuthUtil;
import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthUtil authUtil;

    public DashboardController(DashboardService dashboardService, AuthUtil authUtil) {
        this.dashboardService = dashboardService;
        this.authUtil = authUtil;
    }

    /**
     * @param month optional, format YYYY-MM. Defaults to the current month.
     */
    @GetMapping("/summary")
    public DashboardResponse getSummary(@RequestParam(required = false) String month) {
        return dashboardService.getSummary(authUtil.getCurrentUserId(), month);
    }
}
