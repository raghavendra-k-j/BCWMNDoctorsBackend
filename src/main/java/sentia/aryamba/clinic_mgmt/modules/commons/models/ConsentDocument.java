package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ConsentDocument {
    private String url;
    private Integer version;
}