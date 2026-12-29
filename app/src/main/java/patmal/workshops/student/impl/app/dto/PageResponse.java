package patmal.workshops.student.impl.app.dto;

import java.util.List;

// the envelope of every list
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    // Part I: no real paging, everything is one page
    public static <T> PageResponse<T> of(List<T> all) {
        return new PageResponse<>(all, 0, all.size(), all.size(), all.isEmpty() ? 0 : 1);
    }
}
