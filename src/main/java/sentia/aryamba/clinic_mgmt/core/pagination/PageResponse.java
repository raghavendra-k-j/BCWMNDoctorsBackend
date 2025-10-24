package sentia.aryamba.clinic_mgmt.core.pagination;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;      // records on the current page
    private int page;             // current page
    private int size;             // page size
    private long totalElements;   // total number of records
    private int totalPages;       // total pages
    private boolean last;         // the last page
}