package nghia0106.Service;

import java.time.LocalDate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class AdminDailyReportScheduler {
    private final AdminService adminService;

    public AdminDailyReportScheduler(AdminService adminService) {
        this.adminService = adminService;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Ho_Chi_Minh")
    public void sendDailyRevenueReport() {
        LocalDate reportDate = LocalDate.now().minusDays(1);
        adminService.sendRevenueReportEmail("day", reportDate);
    }
}
