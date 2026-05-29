package com.zuji.zuji.common.page;

import lombok.Data;

import java.util.List;

/** 通用分页返回 */
@Data
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long page;
    private long pageSize;
    private boolean hasMore;

    public static <T> PageResult<T> of(List<T> records, long total, long page, long pageSize) {
        PageResult<T> r = new PageResult<>();
        r.setRecords(records);
        r.setTotal(total);
        r.setPage(page);
        r.setPageSize(pageSize);
        // total = -1 表示"还有更多"（不查总数的场景）
        r.setHasMore(total == -1L || page * pageSize < total);
        return r;
    }
}
