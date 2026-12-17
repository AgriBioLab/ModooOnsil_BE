package kr.swdl.modooonsil.common.dto;

import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Value;

import java.util.List;

@Schema(description = "페이지 응답")
@Value
public class PageResponse<T> {
    @Schema(description = "이 페이지의 항목")
    List<T> items;
    @Schema(description = "현재 페이지 번호(1부터)", example = "1")
    int page;
    @Schema(description = "한 페이지 개수", example = "10")
    int size;
    @Schema(description = "전체 항목 수", example = "42")
    long total;
    @Schema(description = "전체 페이지 수", example = "5")
    int totalPages;

    public static <T> PageResponse<T> from(PageInfo<T> result) {
        return new PageResponse<>(result.getList(), result.getPageNum(), result.getPageSize(),
                result.getTotal(), result.getPages());
    }
}
