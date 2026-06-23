package edu.rutmiit.demo.coworkingrest.storage;

import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceStatus;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, WorkspaceResponse> workspaces = new ConcurrentHashMap<>();
    public final Map<Long, BookingResponse> bookings = new ConcurrentHashMap<>();

    public final AtomicLong workspaceSequence = new AtomicLong(0);
    public final AtomicLong bookingSequence = new AtomicLong(1000);

    @PostConstruct
    public void init() {
        long w1 = workspaceSequence.incrementAndGet();
        WorkspaceResponse meetingRoom = WorkspaceResponse.builder()
                .id(w1)
                .name("Переговорная «Меркурий»")
                .type(WorkspaceType.MEETING_ROOM)
                .location("3 этаж, зона B")
                .capacity(8)
                .pricePerHour(750.0)
                .status(WorkspaceStatus.AVAILABLE)
                .lastBookedAt(LocalDateTime.now().minusHours(3))
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();
        workspaces.put(w1, meetingRoom);

        long w2 = workspaceSequence.incrementAndGet();
        workspaces.put(w2, WorkspaceResponse.builder()
                .id(w2)
                .name("Рабочее место №14")
                .type(WorkspaceType.DESK)
                .location("2 этаж, опенспейс")
                .capacity(1)
                .pricePerHour(200.0)
                .status(WorkspaceStatus.AVAILABLE)
                .lastBookedAt(LocalDateTime.now().minusDays(1))
                .createdAt(LocalDateTime.now().minusDays(20))
                .build());

        long b1 = bookingSequence.incrementAndGet();
        bookings.put(b1, BookingResponse.builder()
                .id(b1)
                .workspaceId(w1)
                .workspaceName(meetingRoom.getName())
                .userName("Иван Петров")
                .startTime(Instant.now().minusSeconds(7200))
                .endTime(Instant.now().minusSeconds(3600))
                .totalPrice(750.0)
                .createdAt(Instant.now().minusSeconds(10800))
                .build());
    }
}
