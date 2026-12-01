package com.mootcourtclub.web.dto.portal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Generic response DTO for paginated results on public portal.
 *
 * @param <T> element type in the page
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    private boolean isFirst;
    private boolean isLast;

    /**
     * Helper method returning 1-based page number for Thymeleaf view display.
     *
     * @return current 1-based page number
     */
    public int getCurrentPage() {
        return page + 1;
    }

    /**
     * Builds a PageResponse directly from a Spring Data Page of the same item type.
     *
     * @param springPage the Spring Data Page
     * @param <T>        item type
     * @return PageResponse instance
     */
    public static <T> PageResponse<T> from(Page<T> springPage) {
        if (springPage == null) {
            return empty(0, 0);
        }
        return PageResponse.<T>builder()
                .content(springPage.getContent() != null ? springPage.getContent() : Collections.emptyList())
                .page(springPage.getNumber())
                .size(springPage.getSize())
                .totalElements(springPage.getTotalElements())
                .totalPages(springPage.getTotalPages())
                .hasNext(springPage.hasNext())
                .hasPrevious(springPage.hasPrevious())
                .isFirst(springPage.isFirst())
                .isLast(springPage.isLast())
                .build();
    }

    /**
     * Builds a PageResponse from a Spring Data Page using a transformation function for elements.
     *
     * @param springPage the Spring Data Page
     * @param mapper     transformation function
     * @param <T>        target DTO type
     * @param <E>        source entity type
     * @return PageResponse instance
     */
    public static <T, E> PageResponse<T> from(Page<E> springPage, Function<E, T> mapper) {
        if (springPage == null) {
            return empty(0, 0);
        }
        List<T> mappedContent = (springPage.getContent() != null && mapper != null)
                ? springPage.getContent().stream().map(mapper).toList()
                : Collections.emptyList();

        return PageResponse.<T>builder()
                .content(mappedContent)
                .page(springPage.getNumber())
                .size(springPage.getSize())
                .totalElements(springPage.getTotalElements())
                .totalPages(springPage.getTotalPages())
                .hasNext(springPage.hasNext())
                .hasPrevious(springPage.hasPrevious())
                .isFirst(springPage.isFirst())
                .isLast(springPage.isLast())
                .build();
    }

    /**
     * Returns an empty PageResponse for given page index and size.
     *
     * @param page page index (0-based)
     * @param size page size
     * @param <T>  item type
     * @return empty PageResponse
     */
    public static <T> PageResponse<T> empty(int page, int size) {
        return PageResponse.<T>builder()
                .content(Collections.emptyList())
                .page(Math.max(0, page))
                .size(Math.max(0, size))
                .totalElements(0L)
                .totalPages(0)
                .hasNext(false)
                .hasPrevious(false)
                .isFirst(true)
                .isLast(true)
                .build();
    }
}
