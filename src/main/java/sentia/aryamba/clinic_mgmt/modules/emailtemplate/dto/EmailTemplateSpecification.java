package sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto;

import org.springframework.data.jpa.domain.Specification;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

public class EmailTemplateSpecification {

    public static Specification<EmailTemplate> hasSearch(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return null;
            }
            String likePattern = "%" + keyword.toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("name")), likePattern),
                    cb.like(cb.lower(root.get("type")), likePattern),
                    cb.like(cb.lower(root.get("city")), likePattern)
            );
        };
    }

    public static Specification<EmailTemplate> hasEmailSubLike(String name) {
        return (root, query, cb) -> name == null
                ? null
                : cb.like(cb.lower(root.get("email_temp_subject")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<EmailTemplate> hasType(String type) {
        return (root, query, cb) -> type == null
                ? null
                : cb.equal(root.get("type"), type);
    }

    public static Specification<EmailTemplate> isActive(Boolean active) {
        return (root, query, cb) -> active == null
                ? null
                : cb.equal(root.get("active"), active);
    }
}
