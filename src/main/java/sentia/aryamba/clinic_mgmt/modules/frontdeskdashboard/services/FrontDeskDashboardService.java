package sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.models.FrontDeskDashboardResponse;
import sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.repository.FrontDeskDashboardRepo;


@Service
@RequiredArgsConstructor
public class FrontDeskDashboardService {

    private final FrontDeskDashboardRepo appointmentRepository;

    public FrontDeskDashboardResponse getDashboardStats() {

        long todaysAppointments = appointmentRepository.countTodaysAppointments();
        long pendingConfirmations = appointmentRepository.countPendingConfirmation();
//        long checkedInPatients = appointmentRepository.countCheckedInPatients();
        long checkedInPatients = 0L;
        double todaysRevenue = appointmentRepository.sumTodaysRevenue();

        return new FrontDeskDashboardResponse(
                todaysAppointments,
                pendingConfirmations,
                checkedInPatients,
                todaysRevenue
        );
    }
}

