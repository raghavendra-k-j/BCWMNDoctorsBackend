package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.PermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.PermissionGroupEntity;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleTypePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.projs.PermissionQueryRow;

import java.util.List;

@Repository
public class PermissionQueryRepoImpl implements PermissionQueryRepo {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<PermissionQueryRow> findPermissionRowsByRoleType(RoleType roleType) {

        String projection = "new %s(".formatted(PermissionQueryRow.class.getName()) +
                "g.id, g.name, COALESCE(g.displayOrder, 0), " +
                "p.id, p.name, p.description, p.implicitIds, COALESCE(p.displayOrder, 0)" +
                ")";

        String jpql = """
                SELECT %s
                FROM %s p, %s g, %s rtp
                WHERE g.id = p.groupId
                  AND rtp.permissionId = p.id
                  AND rtp.roleType = :roleType
                ORDER BY COALESCE(g.displayOrder, 0) ASC, g.name ASC,
                         COALESCE(p.displayOrder, 0) ASC, p.name ASC
                """.formatted(
                projection,
                PermissionEntity.class.getName(),
                PermissionGroupEntity.class.getName(),
                RoleTypePermissionEntity.class.getName()
        );

        TypedQuery<PermissionQueryRow> query = em.createQuery(jpql, PermissionQueryRow.class);
        query.setParameter("roleType", roleType);
        return query.getResultList();
    }
}
