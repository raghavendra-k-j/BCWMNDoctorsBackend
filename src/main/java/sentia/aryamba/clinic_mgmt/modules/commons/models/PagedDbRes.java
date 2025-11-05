package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PagedDbRes<T> {
    private List<T> content;
    private Long totalElements;
}
