package edu.rutmiit.demo.coworkingrest.service;

import edu.rutmiit.demo.coworkingapicontract.dto.*;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceStatus;
import edu.rutmiit.demo.coworkingapicontract.dto.enums.WorkspaceType;
import edu.rutmiit.demo.coworkingapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.coworkingrest.event.WorkspaceEventPublisher;
import edu.rutmiit.demo.coworkingrest.storage.InMemoryStorage;
import edu.rutmiit.demo.coworkingrest.types.WorkspaceListFilter;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class WorkspaceService {

    private final InMemoryStorage storage;
    private final WorkspaceEventPublisher eventPublisher;

    public WorkspaceService(InMemoryStorage storage, WorkspaceEventPublisher eventPublisher) {
        this.storage = storage;
        this.eventPublisher = eventPublisher;
    }

    public PagedResponse<WorkspaceResponse> findAll(int page, int size, WorkspaceListFilter filter) {
        Stream<WorkspaceResponse> stream = storage.workspaces.values().stream()
                .sorted(Comparator.comparingLong(WorkspaceResponse::getId));

        WorkspaceType typeFilter = parseEnum(WorkspaceType.class, filter.type());
        if (typeFilter != null) {
            stream = stream.filter(w -> w.getType() == typeFilter);
        }
        WorkspaceStatus statusFilter = parseEnum(WorkspaceStatus.class, filter.status());
        if (statusFilter != null) {
            stream = stream.filter(w -> w.getStatus() == statusFilter);
        }

        return paginate(stream.toList(), page, size);
    }

    public WorkspaceResponse findById(Long id) {
        return Optional.ofNullable(storage.workspaces.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Workspace", id));
    }

    public WorkspaceResponse create(CreateWorkspaceRequest request) {
        long id = storage.workspaceSequence.incrementAndGet();
        WorkspaceResponse w = WorkspaceResponse.builder()
                .id(id)
                .name(request.name())
                .type(request.type())
                .location(request.location())
                .capacity(request.capacity())
                .pricePerHour(request.pricePerHour())
                .status(WorkspaceStatus.AVAILABLE)
                .lastBookedAt(null)
                .createdAt(LocalDateTime.now())
                .build();
        storage.workspaces.put(id, w);
        eventPublisher.publishCreated(w);
        return w;
    }

    public WorkspaceResponse update(Long id, UpdateWorkspaceRequest request) {
        WorkspaceResponse existing = findById(id);
        WorkspaceResponse updated = WorkspaceResponse.builder()
                .id(id)
                .name(request.name())
                .type(request.type())
                .location(request.location())
                .capacity(request.capacity())
                .pricePerHour(request.pricePerHour())
                .status(request.status())
                .lastBookedAt(existing.getLastBookedAt())
                .createdAt(existing.getCreatedAt())
                .build();
        storage.workspaces.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public WorkspaceResponse patch(Long id, PatchWorkspaceRequest request) {
        WorkspaceResponse existing = findById(id);
        WorkspaceResponse patched = WorkspaceResponse.builder()
                .id(id)
                .name(request.name() != null ? request.name() : existing.getName())
                .type(request.type() != null ? request.type() : existing.getType())
                .location(request.location() != null ? request.location() : existing.getLocation())
                .capacity(request.capacity() != null ? request.capacity() : existing.getCapacity())
                .pricePerHour(request.pricePerHour() != null ? request.pricePerHour() : existing.getPricePerHour())
                .status(request.status() != null ? request.status() : existing.getStatus())
                .lastBookedAt(existing.getLastBookedAt())
                .createdAt(existing.getCreatedAt())
                .build();
        storage.workspaces.put(id, patched);
        eventPublisher.publishUpdated(patched);
        return patched;
    }

    public void delete(Long id) {
        WorkspaceResponse w = findById(id);
        int cancelled = (int) storage.bookings.values().stream()
                .filter(b -> b.getWorkspaceId().equals(id))
                .count();
        storage.bookings.entrySet().removeIf(e -> e.getValue().getWorkspaceId().equals(id));
        storage.workspaces.remove(id);
        eventPublisher.publishDeleted(w, cancelled);
    }

    public void markBooked(Long id, LocalDateTime when) {
        WorkspaceResponse w = findById(id);
        WorkspaceResponse updated = WorkspaceResponse.builder()
                .id(w.getId()).name(w.getName()).type(w.getType())
                .location(w.getLocation()).capacity(w.getCapacity())
                .pricePerHour(w.getPricePerHour()).status(w.getStatus())
                .lastBookedAt(when).createdAt(w.getCreatedAt())
                .build();
        storage.workspaces.put(id, updated);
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

    private static <T> PagedResponse<T> paginate(List<T> all, int page, int size) {
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<T> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }
}
