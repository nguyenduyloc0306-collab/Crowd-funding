package com.pot.sparkhub.service.impl;

import com.pot.sparkhub.dto.BackingCreateDTO;
import com.pot.sparkhub.dto.BackingDetailDTO;
import com.pot.sparkhub.entity.Backing;
import com.pot.sparkhub.entity.Project;
import com.pot.sparkhub.entity.ProjectReward;
import com.pot.sparkhub.entity.User;
import com.pot.sparkhub.mapper.BackingMapper;
import com.pot.sparkhub.mapper.ProjectMapper;
import com.pot.sparkhub.mapper.RewardMapper;
import com.pot.sparkhub.service.BackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class BackingServiceImpl implements BackingService {

    @Autowired
    private BackingMapper backingMapper;

    @Autowired
    private RewardMapper rewardMapper;

    @Autowired
    private ProjectMapper projectMapper;

    // Trạng thái đơn (hằng số)
    private static final Integer STATUS_PENDING = 0;
    private static final Integer STATUS_PAID = 1;
    private static final Integer STATUS_CANCELED = 2;

    // Trạng thái dự án (hằng số)
    private static final Integer PROJECT_STATUS_ACTIVE = 1; // đang gọi vốn

    // Lấy người dùng đang đăng nhập
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() instanceof String) {
            throw new RuntimeException("Người dùng chưa đăng nhập");
        }
        return (User) auth.getPrincipal();
    }

    /**
     * 1. Tạo đơn (bước 1)
     */
    @Override
    @Transactional // Đảm bảo truy vấn và tạo đơn là nguyên tử
    public Backing createBacking(BackingCreateDTO createDTO) {
        User user = getCurrentUser();
        Long rewardId = createDTO.getRewardId();

        // 1. Kiểm tra gói thưởng
        ProjectReward reward = rewardMapper.findById(rewardId);
        if (reward == null) {
            throw new RuntimeException("Gói thưởng không tồn tại");
        }

        // 2. Kiểm tra dự án
        Project project = projectMapper.findProjectById(reward.getProjectId());
        if (project == null) {
            throw new RuntimeException("Dự án không tồn tại");
        }

        // 3. Dự án còn đang gọi vốn không?
        if (!Objects.equals(project.getStatus(), PROJECT_STATUS_ACTIVE)) {
            throw new RuntimeException("Dự án không ở trạng thái đang gọi vốn");
        }

        // 4. Dự án đã quá hạn chưa?
        if (LocalDateTime.now().isAfter(project.getEndTime())) {
            throw new RuntimeException("Dự án đã quá hạn gọi vốn");
        }

        // (Lưu ý: số suất chỉ được khóa và trừ ở bước thanh toán)

        // 5. Tạo đối tượng Backing
        Backing backing = new Backing();
        backing.setBackerId(user.getId());
        backing.setProjectId(project.getId());
        backing.setRewardId(rewardId);
        backing.setBackingAmount(reward.getAmount()); // Số tiền lấy theo gói thưởng
        backing.setStatus(STATUS_PENDING); // 0: chờ thanh toán
        backing.setCreateTime(LocalDateTime.now());

        // 6. Ghi vào cơ sở dữ liệu
        backingMapper.insert(backing); // ID được gán ngược lại
        return backing;
    }

    /**
     * 2. Thanh toán giả lập (bước 2, giao dịch chính)
     */
    @Override
    @Transactional // Bắt buộc có transaction để mọi thao tác là nguyên tử
    @Caching(evict = {
            // Thanh toán thành công thì phải xóa cache
            @CacheEvict(value = "project", key = "#result.projectId"),
            @CacheEvict(value = "projectList", allEntries = true)
    })
    public Backing executePayment(Long backingId) {
        User user = getCurrentUser();

        // --- 1. Khóa đơn ---
        Backing backing = backingMapper.findByIdForUpdate(backingId);

        // Kiểm tra 1: đơn có tồn tại không
        if (backing == null) {
            throw new RuntimeException("Đơn không tồn tại");
        }
        // Kiểm tra 2: quyền sở hữu đơn
        if (!Objects.equals(backing.getBackerId(), user.getId())) {
            throw new AccessDeniedException("Bạn không có quyền thao tác đơn này");
        }
        // Kiểm tra 3: đơn còn "chờ thanh toán" không
        if (!Objects.equals(backing.getStatus(), STATUS_PENDING)) {
            throw new RuntimeException("Trạng thái đơn không hợp lệ (có thể đã thanh toán hoặc đã hủy)");
        }

        // --- 2. Khóa gói thưởng (kiểm tra số suất) ---
        ProjectReward reward = rewardMapper.findByIdForUpdate(backing.getRewardId());
        if (reward == null) {
            throw new RuntimeException("Gói thưởng không tồn tại");
        }

        // Kiểm tra 4: số suất (nếu stock khác null)
        if (reward.getStock() != null) {
            if (reward.getStock() <= 0) {
                throw new RuntimeException("Gói thưởng đã hết suất");
            }
            // Trừ số suất
            reward.setStock(reward.getStock() - 1);
            rewardMapper.update(reward); // Cập nhật số suất
        }

        // --- 3. Khóa dự án (cộng tiền) ---
        Project project = projectMapper.findProjectByIdForUpdate(backing.getProjectId());
        if (project == null) {
            throw new RuntimeException("Dự án không tồn tại");
        }

        // Kiểm tra 5: xác nhận lại trạng thái dự án (phòng trường hợp đổi giữa lúc tạo đơn và thanh toán)
        if (!Objects.equals(project.getStatus(), PROJECT_STATUS_ACTIVE) ||
                LocalDateTime.now().isAfter(project.getEndTime())) {
            throw new RuntimeException("Dự án đã kết thúc hoặc đổi trạng thái, thanh toán thất bại");
        }

        // Thao tác chính 1: cộng số tiền hiện tại của dự án
        project.setCurrentAmount(project.getCurrentAmount().add(backing.getBackingAmount()));
        projectMapper.updateProject(project); // (dùng câu update động)

        // Thao tác chính 2: cập nhật trạng thái đơn
        backing.setStatus(STATUS_PAID); // 1: đã thanh toán
        backingMapper.update(backing);

        return backing;
    }

    // Trả về RspCode theo quy ước IPN của VNPAY
    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "project", allEntries = true),
            @CacheEvict(value = "projectList", allEntries = true)
    })
    public String confirmVnpay(Long backingId, java.math.BigDecimal amount, boolean paid) {
        Backing backing = backingMapper.findByIdForUpdate(backingId);
        if (backing == null) return "01";
        if (backing.getBackingAmount().compareTo(amount) != 0) return "04";
        // Tiền về sau khi đơn đã bị hủy: ghi nhận để hoàn tiền, không cộng vào dự án
        if (paid && Objects.equals(backing.getStatus(), STATUS_CANCELED)) {
            backing.setStatus(3);
            backingMapper.update(backing);
            return "00";
        }
        if (!Objects.equals(backing.getStatus(), STATUS_PENDING)) return "02";
        if (!paid) return "00"; // giữ trạng thái chờ để thanh toán lại

        ProjectReward reward = rewardMapper.findByIdForUpdate(backing.getRewardId());
        Project project = projectMapper.findProjectByIdForUpdate(backing.getProjectId());
        boolean soldOut = reward.getStock() != null && reward.getStock() <= 0;
        boolean closed = !Objects.equals(project.getStatus(), PROJECT_STATUS_ACTIVE)
                || LocalDateTime.now().isAfter(project.getEndTime());
        if (soldOut || closed) {
            backing.setStatus(3); // đã trả tiền nhưng không nhận được suất: cần hoàn tiền
        } else {
            if (reward.getStock() != null) {
                reward.setStock(reward.getStock() - 1);
                rewardMapper.update(reward);
            }
            project.setCurrentAmount(project.getCurrentAmount().add(backing.getBackingAmount()));
            projectMapper.updateProject(project);
            backing.setStatus(STATUS_PAID);
        }
        backingMapper.update(backing);
        return "00";
    }

    /**
     * 3. Lấy danh sách đơn của tôi
     */
    @Override
    public List<BackingDetailDTO> getMyBackings() {
        User user = getCurrentUser();
        return backingMapper.findBackingsByUserId(user.getId());
    }
}