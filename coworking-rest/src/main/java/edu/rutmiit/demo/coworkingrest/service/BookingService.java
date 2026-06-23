package edu.rutmiit.demo.coworkingrest.service;

import edu.rutmiit.demo.coworkingapicontract.dto.BookingResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.CreateBookingRequest;
import edu.rutmiit.demo.coworkingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.WorkspaceResponse;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import edu.rutmiit.demo.coworkingapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.coworkingrest.event.BookingEventPublisher;
import edu.rutmiit.demo.coworkingrest.storage.InMemoryStorage;
import edu.rutmiit.demo.coworkingrest.types.BookingListFilter;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class BookingService {

    private final InMemoryStorage storage;
    private final WorkspaceService workspaceService;
    private final BookingEventPublisher eventPublisher;

    public BookingService(InMemoryStorage storage,
                          WorkspaceService workspaceService,
                          BookingEventPublisher eventPublisher) {
        this.storage = storage;
        this.workspaceService = workspaceService;
        this.eventPublisher = eventPublisher;
    }

    public BookingResponse findById(Long id) {
        return Optional.ofNullable(storage.bookings.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    public PagedResponse<BookingResponse> findAll(int page, int size, BookingListFilter filter) {
        Stream<BookingResponse> stream = storage.bookings.values().stream()
                .sorted(Comparator.comparingLong(BookingResponse::getId));

        if (filter.workspaceId() != null) {
            stream = stream.filter(b -> filter.workspaceId().equals(b.getWorkspaceId()));
        }
        WorkspaceType typeFilter = parseEnum(WorkspaceType.class, filter.workspaceType());
        if (typeFilter != null) {
            stream = stream.filter(b -> {
                WorkspaceResponse w = storage.workspaces.get(b.getWorkspaceId());
                return w != null && w.getType() == typeFilter;
            });
        }
        if (filter.from() != null) {
            Instant from = filter.from();
            stream = stream.filter(b -> b.getStartTime() != null && !b.getStartTime().isBefore(from));
        }
        if (filter.to() != null) {
            Instant to = filter.to();
            stream = stream.filter(b -> b.getEndTime() != null && !b.getEndTime().isAfter(to));
        }

        List<BookingResponse> all = stream.toList();
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int fromIdx = page * size;
        int toIdx = Math.min(fromIdx + size, totalElements);
        List<BookingResponse> content = (fromIdx >= totalElements) ? List.of() : all.subList(fromIdx, toIdx);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public PagedResponse<BookingResponse> findAllForWorkspace(Long workspaceId, int page, int size) {
        workspaceService.findById(workspaceId);
        return findAll(page, size, new BookingListFilter(workspaceId, null, null, null));
    }

    public BookingResponse create(CreateBookingRequest request) {
        WorkspaceResponse workspace = workspaceService.findById(request.workspaceId());

        if (request.endTime().isBefore(request.startTime()) || request.endTime().equals(request.startTime())) {
            throw new IllegalArgumentException("Время окончания должно быть позже времени начала");
        }

        long minutes = Duration.between(request.startTime(), request.endTime()).toMinutes();
        double hours = minutes / 60.0;
        double totalPrice = Math.round(workspace.getPricePerHour() * hours * 100.0) / 100.0;

        long id = storage.bookingSequence.incrementAndGet();
        BookingResponse booking = BookingResponse.builder()
                .id(id)
                .workspaceId(workspace.getId())
                .workspaceName(workspace.getName())
                .userName(request.userName())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .totalPrice(totalPrice)
                .createdAt(Instant.now())
                .build();
        storage.bookings.put(id, booking);

        workspaceService.markBooked(workspace.getId(),
                LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC));

        eventPublisher.publishCreated(booking);
        return booking;
    }

    public void cancel(Long id) {
        BookingResponse b = findById(id);
        storage.bookings.remove(id);
        eventPublisher.publishCancelled(b);
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> enumType, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
