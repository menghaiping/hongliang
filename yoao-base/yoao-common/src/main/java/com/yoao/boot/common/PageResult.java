package com.yoao.boot.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 结果对象。
 */
@Data
@AllArgsConstructor
@Schema(description = "分页结果")
public class PageResult<T> {

    /**
     * 。
     */
    @Schema(description = "当前页码", example = "1")
    private long pageNum;

    /**
     * 规模。
     */
    @Schema(description = "每页条数", example = "10")
    private long pageSize;

    /**
     * total。
     */
    @Schema(description = "总记录数", example = "100")
    private long total;

    /**
     * 。
     */
    @Schema(description = "当前页数据")
    private List<T> records;
}
