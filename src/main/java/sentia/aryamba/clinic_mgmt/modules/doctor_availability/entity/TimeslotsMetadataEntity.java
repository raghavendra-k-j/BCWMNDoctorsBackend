package sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "doctor_slot_generation_meta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeslotsMetadataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "timeslots_metadata_id")
    private Long timeslotsMetadataId;

    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    @Column(name = "lastgenerated_availability_id", nullable = false)
    private Long lastGeneratedAvailabilityId;
}
