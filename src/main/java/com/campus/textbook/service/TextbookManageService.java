package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.Result;
import com.campus.textbook.common.enums.ConditionLevel;
import com.campus.textbook.dto.TextbookPublishDTO;
import com.campus.textbook.dto.TextbookQueryDTO;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.TextbookImage;
import com.campus.textbook.mapper.TextbookImageMapper;
import com.campus.textbook.mapper.TextbookMapper;
import com.campus.textbook.vo.TextbookListVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 教材管理服务（发布、编辑、上下架、删除）。
 */
@Service
public class TextbookManageService {

    private final TextbookMapper textbookMapper;
    private final TextbookImageMapper textbookImageMapper;
    private final TextbookService textbookService;

    public TextbookManageService(TextbookMapper textbookMapper,
                                 TextbookImageMapper textbookImageMapper,
                                 TextbookService textbookService) {
        this.textbookMapper = textbookMapper;
        this.textbookImageMapper = textbookImageMapper;
        this.textbookService = textbookService;
    }

    /**
     * 发布教材。
     *
     * @param sellerId 卖家 ID
     * @return 新教材 ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long sellerId, TextbookPublishDTO dto) {
        validate(dto);

        Textbook textbook = new Textbook();
        textbook.setSellerId(sellerId);
        textbook.setCategoryId(dto.getCategoryId());
        textbook.setTitle(dto.getTitle().trim());
        textbook.setIsbn(blankToNull(dto.getIsbn()));
        textbook.setAuthor(blankToNull(dto.getAuthor()));
        textbook.setPublisher(blankToNull(dto.getPublisher()));
        textbook.setEdition(blankToNull(dto.getEdition()));
        textbook.setCourseName(blankToNull(dto.getCourseName()));
        textbook.setCollege(blankToNull(dto.getCollege()));
        textbook.setPrice(dto.getPrice());
        textbook.setOriginalPrice(dto.getOriginalPrice());
        textbook.setConditionLevel(dto.getConditionLevel());
        textbook.setConditionDesc(blankToNull(dto.getConditionDesc()));
        textbook.setDescription(blankToNull(dto.getDescription()));
        textbook.setTradeMethod(dto.getTradeMethod());
        textbook.setTradePlace(blankToNull(dto.getTradePlace()));
        textbook.setContact(blankToNull(dto.getContact()));
        textbook.setStock(dto.getStock() == null ? 1 : dto.getStock());
        textbook.setSales(0);
        textbook.setViewCount(0);
        // 发布后进入待审核状态，需管理员审核通过后才可展示
        textbook.setAuditStatus("PENDING");
        textbook.setVersion(0);
        textbook.setIsDeleted(0);
        textbook.setCoverUrl(firstImage(dto));

        textbookMapper.insert(textbook);

        // 保存图片列表
        saveImages(textbook.getId(), dto.getImageUrls());

        return textbook.getId();
    }

    /**
     * 编辑教材。
     *
     * <p>已上架的教材编辑后重新进入待审核（防止违禁品规避审核）—— v1.0 简化处理：
     * 编辑后将 {@code audit_status} 重置为 {@code PENDING}，管理员重新审核。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(Long sellerId, TextbookPublishDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("缺少教材 ID");
        }
        validate(dto);

        Textbook textbook = textbookMapper.selectById(dto.getId());
        if (textbook == null) {
            throw new BusinessException("教材不存在");
        }
        if (!sellerId.equals(textbook.getSellerId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "只能编辑自己发布的教材");
        }

        textbook.setCategoryId(dto.getCategoryId());
        textbook.setTitle(dto.getTitle().trim());
        textbook.setIsbn(blankToNull(dto.getIsbn()));
        textbook.setAuthor(blankToNull(dto.getAuthor()));
        textbook.setPublisher(blankToNull(dto.getPublisher()));
        textbook.setEdition(blankToNull(dto.getEdition()));
        textbook.setCourseName(blankToNull(dto.getCourseName()));
        textbook.setCollege(blankToNull(dto.getCollege()));
        textbook.setPrice(dto.getPrice());
        textbook.setOriginalPrice(dto.getOriginalPrice());
        textbook.setConditionLevel(dto.getConditionLevel());
        textbook.setConditionDesc(blankToNull(dto.getConditionDesc()));
        textbook.setDescription(blankToNull(dto.getDescription()));
        textbook.setTradeMethod(dto.getTradeMethod());
        textbook.setTradePlace(blankToNull(dto.getTradePlace()));
        textbook.setContact(blankToNull(dto.getContact()));
        textbook.setStock(dto.getStock() == null ? textbook.getStock() : dto.getStock());
        textbook.setCoverUrl(firstImage(dto));
        // 重新提交审核
        textbook.setAuditStatus("PENDING");
        textbook.setAuditRemark(null);
        textbook.setAuditorId(null);
        textbook.setAuditTime(null);

        textbookMapper.updateById(textbook);

        // 重置图片
        textbookImageMapper.deleteByTextbookId(textbook.getId());
        saveImages(textbook.getId(), dto.getImageUrls());
    }

    /**
     * 卖家下架/上架。
     */
    @Transactional(rollbackFor = Exception.class)
    public void toggleShelf(Long sellerId, Long textbookId) {
        Textbook textbook = textbookMapper.selectById(textbookId);
        if (textbook == null) {
            throw new BusinessException("教材不存在");
        }
        if (!sellerId.equals(textbook.getSellerId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "只能操作自己发布的教材");
        }
        if ("OFF_SHELF".equals(textbook.getAuditStatus())) {
            // 下架后想重新上架，回归待审核
            textbook.setAuditStatus("PENDING");
            textbook.setAuditRemark("卖家重新上架，等待审核");
            textbook.setAuditorId(null);
            textbook.setAuditTime(null);
        } else if ("APPROVED".equals(textbook.getAuditStatus())) {
            textbook.setAuditStatus("OFF_SHELF");
            textbook.setAuditRemark("卖家主动下架");
        } else {
            throw new BusinessException("当前状态不允许上架/下架");
        }
        textbookMapper.updateById(textbook);
    }

    /**
     * 卖家删除教材（仅限未售出的待审核/已驳回）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long sellerId, Long textbookId) {
        Textbook textbook = textbookMapper.selectById(textbookId);
        if (textbook == null) {
            throw new BusinessException("教材不存在");
        }
        if (!sellerId.equals(textbook.getSellerId())) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "只能删除自己发布的教材");
        }
        if ("APPROVED".equals(textbook.getAuditStatus()) && textbook.getSales() != null && textbook.getSales() > 0) {
            throw new BusinessException("已成交的教材不能删除，可选择下架");
        }
        if ("APPROVED".equals(textbook.getAuditStatus()) && (textbook.getSales() == null || textbook.getSales() == 0)) {
            throw new BusinessException("已通过审核且在售的教材请先下架再删除");
        }
        textbookMapper.deleteById(textbookId);
    }

    /** 我的发布列表 */
    public PageResult<TextbookListVO> myList(Long sellerId, TextbookQueryDTO query) {
        query.setSellerId(sellerId);
        query.setAuditStatus(null);
        IPage<TextbookListVO> page = textbookMapper.pageQuery(query.toPage(), query);
        for (TextbookListVO vo : page.getRecords()) {
            ConditionLevel level = ConditionLevel.of(vo.getConditionLevel());
            vo.setConditionLevelDesc(level == null ? vo.getConditionLevel() : level.getDesc());
        }
        return PageResult.of(page);
    }

    /** 校验发布入参 */
    private void validate(TextbookPublishDTO dto) {
        if (ConditionLevel.of(dto.getConditionLevel()) == null) {
            throw new BusinessException("请选择正确的成色");
        }
        if (!"PICKUP".equals(dto.getTradeMethod()) && !"EXPRESS".equals(dto.getTradeMethod())) {
            throw new BusinessException("请选择正确的交易方式");
        }
        if (dto.getPrice() != null && dto.getOriginalPrice() != null
                && dto.getPrice().compareTo(dto.getOriginalPrice()) > 0) {
            throw new BusinessException("售价不能高于原价");
        }
    }

    /** 保存图片列表 */
    private void saveImages(Long textbookId, List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return;
        }
        int sort = 0;
        for (String url : imageUrls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            TextbookImage img = new TextbookImage();
            img.setTextbookId(textbookId);
            img.setImageUrl(url.trim());
            img.setSortOrder(sort++);
            textbookImageMapper.insert(img);
        }
    }

    /** 取首图作为封面 */
    private String firstImage(TextbookPublishDTO dto) {
        if (dto.getImageUrls() == null || dto.getImageUrls().isEmpty()) {
            return "/img/book-placeholder.svg";
        }
        for (String url : dto.getImageUrls()) {
            if (url != null && !url.isBlank()) {
                return url.trim();
            }
        }
        return "/img/book-placeholder.svg";
    }

    /** 空串转 null */
    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
