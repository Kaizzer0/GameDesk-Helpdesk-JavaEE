package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.SlaConfigDao;
import com.garena.helpdesk.entity.Priority;
import com.garena.helpdesk.entity.SlaConfig;
import com.garena.helpdesk.entity.User;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.service.AuditService;
import com.garena.helpdesk.service.SlaConfigService;
import java.util.List;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** UC-17 - Admin cau hinh SLA theo tung muc uu tien. */
@Stateless
public class SlaConfigServiceImpl implements SlaConfigService {

    @EJB private SlaConfigDao slaConfigDao;
    @EJB private AuditService auditService;

    @PersistenceContext(unitName = "helpdeskPU")
    private EntityManager em;

    @Override
    public List<SlaConfig> listAll() {
        return slaConfigDao.findAllOrdered();
    }

    @Override
    public void update(String priority, int responseHours, Long adminUserId) {
        Priority p = Priority.valueOf(priority);
        SlaConfig cfg = slaConfigDao.findByPriority(p).orElseThrow(() -> new NotFoundException("Chua co cau hinh cho muc " + priority));
        int old = cfg.getResponseHours();
        cfg.setResponseHours(responseHours);
        cfg.setUpdatedBy(em.getReference(User.class, adminUserId));
        slaConfigDao.update(cfg);

        auditService.logSystem(null, "Admin", "Cap nhat cau hinh SLA (UC-17)",
                priority + "=" + old + "h", priority + "=" + responseHours + "h", null);
    }
}
