package com.garena.helpdesk.dao;

import com.garena.helpdesk.entity.Rating;
import java.util.Optional;

public interface RatingDao extends BaseDao<Rating, Long> {
    Optional<Rating> findByTicket(Long ticketId);
    Double avgScoreByStaff(Long staffId);
    long countByStaff(Long staffId);
}
