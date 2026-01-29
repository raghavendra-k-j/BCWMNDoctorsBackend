package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PagedRes<T> {
    private List<T> content;
    private Long totalElements;
    private Integer pageNumber;
    private Integer pageSize;
}