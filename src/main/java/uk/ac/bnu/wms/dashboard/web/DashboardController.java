package uk.ac.bnu.wms.dashboard.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.bnu.wms.dashboard.application.DashboardSummaryService;
import uk.ac.bnu.wms.dashboard.application.dto.DashboardSummaryResponse;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardSummaryService dashboardSummaryService;

    public DashboardController(DashboardSummaryService dashboardSummaryService) {
        this.dashboardSummaryService = dashboardSummaryService;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return dashboardSummaryService.summarise();
    }
}

