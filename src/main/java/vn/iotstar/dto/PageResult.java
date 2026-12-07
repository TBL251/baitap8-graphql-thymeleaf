package vn.iotstar.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record PageResult<T>(List<T> content, long totalElements, int totalPages, int page, int size) {

    public static <T> PageResult<T> from(Page<T> springPage) {
        return new PageResult<>(
                springPage.getContent(),
                springPage.getTotalElements(),
                springPage.getTotalPages(),
                springPage.getNumber(),
                springPage.getSize());
    }
}
