package sentia.aryamba.clinic_mgmt.modules.filestorage;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SaveFileRes {
    private String absolutePath;
    private String relativeURL;
    private String originalFileName;
    private String savedFileName;
}