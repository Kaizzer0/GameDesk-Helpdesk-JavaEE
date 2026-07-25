package com.garena.helpdesk.service.impl;

import com.garena.helpdesk.dao.FaqArticleDao;
import com.garena.helpdesk.dto.FaqDTO;
import com.garena.helpdesk.exception.NotFoundException;
import com.garena.helpdesk.mapper.FaqMapper;
import com.garena.helpdesk.service.FaqService;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless
public class FaqServiceImpl implements FaqService {

    @EJB private FaqArticleDao faqArticleDao;

    @Override
    public List<FaqDTO> search(String keyword, String category) {
        return faqArticleDao.search(keyword, category).stream().map(FaqMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public FaqDTO getAndTrackView(Long id) {
        var faq = faqArticleDao.findById(id).orElseThrow(() -> new NotFoundException("Khong tim thay bai FAQ"));
        faqArticleDao.incrementViewCount(id);
        return FaqMapper.toDto(faq);
    }
}
