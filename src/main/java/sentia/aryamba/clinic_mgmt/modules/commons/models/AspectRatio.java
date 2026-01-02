package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data model representing a display or image aspect ratio.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AspectRatio {
    private Double width;
    private Double height;
}