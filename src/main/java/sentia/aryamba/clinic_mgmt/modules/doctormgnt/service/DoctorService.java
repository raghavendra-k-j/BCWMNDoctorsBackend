package sentia.aryamba.clinic_mgmt.modules.doctormgnt.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorFeeDTO;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository.DoctorFeeRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorFeeRepository appointmentRepository;

    public Page<DoctorFeeDTO> getFeeHistory(Long doctorId, int page, int size) {
        //RKJ: Comment to fix build issue
//        Pageable pageable = PageRequest.of(page, size, Sort.by("aptDate").descending());
//        return appointmentRepository.getDoctorFeeHistory(doctorId, pageable);
        return null;
    }

    public Page<DoctorFeeDTO> getFeeHistory(Long doctorId, LocalDate from, LocalDate to, int page, int size) {
        //RKJ: Comment to fix build issue
//        Pageable pageable = PageRequest.of(page, size, Sort.by("aptDate").descending());
//        return appointmentRepository.getDoctorFeeHistory(doctorId, from, to, pageable);
        return null;
    }
}
