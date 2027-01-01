package com.pot.sparkhub.scheduler;

import com.pot.sparkhub.mapper.BackingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class BackingScheduler {
    public static final int EXPIRE_MINUTES = 15;

    @Autowired private BackingMapper backingMapper;

    // Chạy mỗi phút, nên đơn bị hủy sau 15 đến 16 phút
    @Scheduled(fixedRate = 60_000)
    public void cancelExpiredBackings() {
        backingMapper.cancelExpired(LocalDateTime.now().minusMinutes(EXPIRE_MINUTES));
    }
}
