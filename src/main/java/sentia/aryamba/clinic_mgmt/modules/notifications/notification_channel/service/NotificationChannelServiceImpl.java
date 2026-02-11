package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.config.NotificationChannelSearchFields;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelResponseDto;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.exception.NotificationChannelAlreadyExistsException;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.exception.NotificationChannelNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository.NotificationChannelRepository;
import sentia.aryamba.clinic_mgmt.utils.PredicateBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationChannelServiceImpl implements NotificationChannelService {

    private final NotificationChannelRepository notificationChannelRepository;

    @Override
    public NotificationChannelDTO createNotificationChannel(NotificationChannelDTO dto) {
        if (notificationChannelRepository.existsByNotifCode(dto.getNotifCode())) {
            throw new NotificationChannelAlreadyExistsException("Notification channel code already exists: " + dto.getNotifCode());
        }
        dto.setCreatedDate(LocalDateTime.now());
        NotificationChannel entity = NotificationChannelResponseDto.toEntity(dto, true);
        entity = notificationChannelRepository.save(entity);
        return NotificationChannelResponseDto.toDTO(entity);
    }



    @Override
    public NotificationChannelDTO updateNotificationChannel(String code, NotificationChannelDTO dto) {
        NotificationChannel entity = notificationChannelRepository.findTopByNotifCodeOrderByNotificationChannelIdDesc(""+code)
                .orElseThrow(() -> new NotificationChannelNotFoundException("Notification channel not found with code: " + code));

        if (!entity.getNotifCode().equals(dto.getNotifCode()) && notificationChannelRepository.existsByNotifCode(dto.getNotifCode())) {
            throw new NotificationChannelAlreadyExistsException("Notification channel code already exists: " + dto.getNotifCode());
        }

        entity.setNotifCode(dto.getNotifCode());
        entity.setNotifName(dto.getNotifName());
        entity.setNotifDescription(dto.getNotifDescription());
        entity.setNotifSmsEnabled(dto.getNotifSmsEnabled());
        entity.setNotifWhatsappEnabled(dto.getNotifWhatsappEnabled());
        entity.setNotifEmailEnabled(dto.getNotifEmailEnabled());
        entity.setNotifInappEnabled(dto.getNotifInappEnabled());
        entity.setIsActive(dto.getIsActive());
        entity.setInactivatedAt(dto.getInactivatedAt());
        entity.setUpdatedBy(dto.getUpdatedBy());
        entity.setUpdatedDate(LocalDateTime.now());

        entity = notificationChannelRepository.save(entity);
        return NotificationChannelResponseDto.toDTO(entity);
    }

    @Override
    public NotificationChannelDTO getNotificationChannelById(String id) {
        NotificationChannel entity = notificationChannelRepository.findTopByNotifCodeOrderByNotificationChannelIdDesc(id)
                .orElseThrow(() -> new NotificationChannelNotFoundException("Notification channel not found with id: " + id));
        return NotificationChannelResponseDto.toDTO(entity);
    }

    @Override
    public void deleteNotificationChannel(String id) {
        NotificationChannel entity = notificationChannelRepository.findTopByNotifCodeOrderByNotificationChannelIdDesc(id)
                .orElseThrow(() -> new NotificationChannelNotFoundException("Notification channel not found with id: " + id));
        notificationChannelRepository.delete(entity);
    }

    public Page<NotificationChannel> searchNotificationChannels(NotificationChannelSearchRequest request) {

        // Sorting
        List<Sort.Order> sortOrders = request.getSortFields() != null && !request.getSortFields().isEmpty()
                ? request.getSortFields().entrySet().stream()
                .filter(e -> NotificationChannelSearchFields.ALLOWED_SORT_FIELDS.contains(e.getKey()))
                .map(e -> new Sort.Order(
                        e.getValue().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                        e.getKey()))
                .collect(Collectors.toList())
                : List.of(new Sort.Order(Sort.Direction.ASC, NotificationChannelSearchFields.DEFAULT_SORT_FIELD));

        // Pagination
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(sortOrders));

        Specification<NotificationChannel> spec = (root, query, cb) -> {
            List<Predicate> predicates = PredicateBuilder.buildPredicates(
                    root, cb,
                    request.getFilters(),
                    request.getOperators(),
                    NotificationChannelSearchFields.ALLOWED_SEARCH_FIELDS
            );
            // Add active = true
            predicates.add(cb.equal(root.get("isActive"), true));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return notificationChannelRepository.findAll(spec, pageable);
    }

    @Override
    public NotificationChannelDTO getNotificationChannelByName(String ntcm_name) {
        NotificationChannel entity = notificationChannelRepository.findByNotifName(ntcm_name)
                                                                  .orElseThrow(
                                                                          () -> new NotificationChannelNotFoundException("Notification channel not found with Name: " + ntcm_name));
        return NotificationChannelResponseDto.toDTO(entity);
    }

    @Override
    public List<NotificationChannelDTO> fetchAllUseCase() {
        List<NotificationChannel> notificationChannels =  notificationChannelRepository.findByIsActiveTrue();
        List<NotificationChannelDTO> result = new ArrayList<>();
        for(NotificationChannel channel : notificationChannels){
            NotificationChannelDTO dto = NotificationChannelResponseDto.toDTO(channel);
            result.add(dto);
        }
        return  result;
    }

}