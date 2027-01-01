package com.pot.sparkhub.scheduler;

import com.pot.sparkhub.entity.Project;
import com.pot.sparkhub.mapper.ProjectMapper;
import com.pot.sparkhub.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class ProjectScheduler {

    private static final Logger log = LoggerFactory.getLogger(ProjectScheduler.class);

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private NotificationService notificationService;

    // Trạng thái dự án (chép từ ProjectServiceImpl)
    private static final Integer STATUS_ACTIVE = 1;     // đang gọi vốn
    private static final Integer STATUS_SUCCESSFUL = 2; // gọi vốn thành công
    private static final Integer STATUS_FAILED = 3;     // gọi vốn thất bại

    /**
     * Tác vụ định kỳ: kiểm tra dự án đến hạn
     * "fixedRate = 3600000" = chạy mỗi 1 giờ (3.600.000 ms)
     * (có thể đổi giá trị này, ví dụ 60000 = mỗi phút, để thử nghiệm)
     */
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void checkExpiredProjects() {
        log.info("Tác vụ định kỳ: bắt đầu kiểm tra dự án đến hạn...");

        // 1. Tìm mọi dự án "đang gọi vốn"
        List<Project> activeProjects = projectMapper.findProjectsByStatus(STATUS_ACTIVE);
        if (activeProjects.isEmpty()) {
            log.info("Tác vụ định kỳ: không có dự án đang gọi vốn.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        int updatedCount = 0;

        for (Project project : activeProjects) {
            // 2. Kiểm tra đến hạn (endTime trước thời điểm hiện tại)
            if (project.getEndTime() != null && project.getEndTime().isBefore(now)) {
                // Đọc lại có khóa để không ghi đè current_amount vừa được thanh toán
                project = projectMapper.findProjectByIdForUpdate(project.getId());

                // 3. Dự án đã đến hạn, xét thành công hay thất bại
                Integer newStatus;
                String notificationType;
                String notificationContent;

                // So sánh BigDecimal: currentAmount >= goalAmount
                if (project.getCurrentAmount().compareTo(project.getGoalAmount()) >= 0) {
                    // --- Thành công ---
                    newStatus = STATUS_SUCCESSFUL;
                    notificationType = "PROJECT_FUNDED";
                    notificationContent = String.format("Tuyệt vời! Dự án '%s' của bạn đã đạt mục tiêu gọi vốn!", project.getTitle());
                } else {
                    // --- Thất bại ---
                    newStatus = STATUS_FAILED;
                    notificationType = "PROJECT_FAILED";
                    notificationContent = String.format("Rất tiếc, dự án '%s' của bạn không đạt mục tiêu trước hạn chót.", project.getTitle());
                }

                // 4. Cập nhật trạng thái dự án trong cơ sở dữ liệu
                project.setStatus(newStatus);
                projectMapper.updateProject(project); // (dùng updateProject có sẵn)
                updatedCount++;
                log.info("Dự án ID: {} đã đến hạn, trạng thái mới: {}", project.getId(), newStatus);

                // 5. Gửi thông báo cho người tạo dự án
                notificationService.sendSystemNotification(
                        project.getCreatorId(),
                        notificationType,
                        notificationContent,
                        "/project/" + project.getId() // Cùng chuyển đến trang chi tiết dự án
                );
            }
        }

        if (updatedCount > 0) {
            log.info("Tác vụ định kỳ: đã cập nhật {} dự án đến hạn.", updatedCount);
        } else {
            log.info("Tác vụ định kỳ: không có dự án đến hạn.");
        }
    }
}