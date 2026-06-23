package edu.rutmiit.demo.coworkingapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Ответ с пагинацией")
public record PagedResponse<T>(
        @Schema(description = "Содержимое страницы") List<T> content,
        @Schema(description = "Номер текущей страницы (с 0)") int pageNumber,
        @Schema(description = "Размер страницы") int pageSize,
        @Schema(description = "Всего элементов") long totalElements,
        @Schema(description = "Всего страниц") int totalPages,
        @Schema(description = "Это последняя страница?") boolean last
) {}
