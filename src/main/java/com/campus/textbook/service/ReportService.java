package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.dto.ReportCreateDTO;
import com.campus.textbook.entity.Report;
import com.campus.textbook.entity.Review;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.ReportMapper;
import com.campus.textbook.mapper.ReviewMapper;
import com.campus.textbook.mapper.TextbookMapper;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.vo.ReportVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报服务：提交举报与管理员处理。
 */
@Service
public class ReportService {

    private static final List<String> TARGET_TYPES = List.of("TEXTBOOK", "USER", "REVIEW");

    private final ReportMapper reportMapper;
    private final TextbookMapper textbookMapper;
    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;
    private final MessageService messageService;

    public ReportService(ReportMapper reportMapper, TextbookMapper textbookMapper,
                         UserMapper userMapper, ReviewMapper reviewMapper,
                         MessageService messageService) {
        this.reportMapper = reportMapper;
        this.textbookMapper = textbookMapper;
        this.userMapper = userMapper;
        this.reviewMapper = reviewMapper;
        this.messageService = messageService;
    }

    /** 提交举报 */
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long reporterId, ReportCreateDTO dto) {
        String targetType = dto.getTargetType() == null ? "" : dto.getTargetType().trim().toUpperCase();
        if (!TARGET_TYPES.contains(targetType)) {
            throw new BusinessException("举报对象类型不正确");
        }
        checkTarget(targetType, dto.getTargetId(), reporterId);

        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(dto.getTargetId());
        report.setReason(dto.getReason() == null ? null : dto.getReason().trim());
        report.setContent(dto.getContent() == null ? null : dto.getContent().trim());
        report.setStatus("PENDING");
        report.setIsDeleted(0);
        report.setCreatedAt(LocalDateTime.now());
        reportMapper.insert(report);
        return report.getId();
    }

    /** 我提交的举报 */
    public PageResult<ReportVO> listMine(Long userId, int page, int size) {
        Page<ReportVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<ReportVO> result = reportMapper.pageByReporter(p, userId);
        return PageResult.of(result);
    }

    /** 后台举报列表 */
    public PageResult<ReportVO> listAll(String status, int page, int size) {
        Page<ReportVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<ReportVO> result = reportMapper.pageAll(p,
                status == null || status.isBlank() ? null : status.trim());
        return PageResult.of(result);
    }

    /**
     * 处理举报。
     *
     * @param result HANDLED 表示举报成立并处置，IGNORED 表示不成立
     */
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long adminId, Long reportId, String result, String remark) {
        Report report = reportMapper.selectById(reportId);
        if (report == null || Integer.valueOf(1).equals(report.getIsDeleted())) {
            throw new BusinessException("举报记录不存在");
        }
        if (!"PENDING".equals(report.getStatus())) {
            throw new BusinessException("该举报已处理");
        }
        String status = result == null ? "" : result.trim().toUpperCase();
        if (!"HANDLED".equals(status) && !"IGNORED".equals(status)) {
            throw new BusinessException("处理结果不正确");
        }
        if ("HANDLED".equals(status)) {
            punishTarget(report);
        }
        report.setStatus(status);
        report.setHandlerId(adminId);
        report.setHandleRemark(remark == null ? null : remark.trim());
        report.setHandledAt(LocalDateTime.now());
        reportMapper.updateById(report);

        String title = "HANDLED".equals(status) ? "举报已处理" : "举报未通过";
        String content = "您提交的举报（" + report.getTargetType() + "）"
                + ("HANDLED".equals(status) ? "经核实成立，平台已处置。" : "经核实暂不成立。")
                + (remark == null || remark.isBlank() ? "" : "说明：" + remark.trim());
        messageService.send(report.getReporterId(), adminId, "REPORT", title, content, "REPORT", reportId);
    }

    private void checkTarget(String type, Long targetId, Long reporterId) {
        switch (type) {
            case "TEXTBOOK" -> {
                Textbook textbook = textbookMapper.selectById(targetId);
                if (textbook == null) {
                    throw new BusinessException("被举报的教材不存在");
                }
            }
            case "USER" -> {
                User user = userMapper.selectById(targetId);
                if (user == null) {
                    throw new BusinessException("被举报的用户不存在");
                }
                if (targetId.equals(reporterId)) {
                    throw new BusinessException("不能举报自己");
                }
            }
            case "REVIEW" -> {
                Review review = reviewMapper.selectById(targetId);
                if (review == null || Integer.valueOf(1).equals(review.getIsDeleted())) {
                    throw new BusinessException("被举报的评价不存在");
                }
                if (review.getReviewerId().equals(reporterId)) {
                    throw new BusinessException("不能举报自己的评价");
                }
            }
            default -> throw new BusinessException("举报对象类型不正确");
        }
    }

    private void punishTarget(Report report) {
        switch (report.getTargetType()) {
            case "TEXTBOOK" -> {
                Textbook textbook = textbookMapper.selectById(report.getTargetId());
                if (textbook != null) {
                    textbook.setAuditStatus("OFF_SHELF");
                    textbook.setAuditRemark("因举报核实违规，平台已下架");
                    textbook.setUpdatedAt(LocalDateTime.now());
                    textbookMapper.updateById(textbook);
                }
            }
            case "USER" -> {
                User user = userMapper.selectById(report.getTargetId());
                if (user != null) {
                    if (user.isAdmin()) {
                        throw new BusinessException("不能封禁管理员账号");
                    }
                    userMapper.updateStatus(user.getId(), "BANNED");
                }
            }
            case "REVIEW" -> {
                Review review = reviewMapper.selectById(report.getTargetId());
                if (review != null) {
                    reviewMapper.logicalDelete(review.getId());
                    userMapper.recalculateCreditScore(review.getRevieweeId());
                }
            }
            default -> {
            }
        }
    }
}
