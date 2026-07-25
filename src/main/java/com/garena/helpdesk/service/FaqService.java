package com.garena.helpdesk.service;

import com.garena.helpdesk.dto.FaqDTO;
import java.util.List;

public interface FaqService {
    List<FaqDTO> search(String keyword, String category);
    FaqDTO getAndTrackView(Long id);
}
