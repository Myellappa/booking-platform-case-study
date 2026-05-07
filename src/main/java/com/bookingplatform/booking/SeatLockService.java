package com.bookingplatform.booking;

import com.bookingplatform.common.BusinessException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SeatLockService {

    private static final Duration LOCK_TTL = Duration.ofMinutes(5);
    private final Map<String, LockRecord> locks = new ConcurrentHashMap<>();

    public void lockSeats(Long showId, Long userId, List<Long> seatIds) {
        cleanupExpiredLocks();
        for (Long seatId : seatIds) {
            String key = key(showId, seatId);
            LockRecord newLock = new LockRecord(userId, Instant.now().plus(LOCK_TTL));
            LockRecord existing = locks.putIfAbsent(key, newLock);
            if (existing != null && !existing.isExpired() && !existing.userId().equals(userId)) {
                throw new BusinessException("Seat " + seatId + " is temporarily locked by another user");
            }
            if (existing != null && existing.isExpired()) {
                locks.replace(key, existing, newLock);
            }
        }
    }

    public void releaseSeats(Long showId, List<Long> seatIds) {
        seatIds.forEach(seatId -> locks.remove(key(showId, seatId)));
    }

    private void cleanupExpiredLocks() {
        locks.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    private String key(Long showId, Long seatId) {
        return showId + ":" + seatId;
    }

    private record LockRecord(Long userId, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
