package com.campus.textbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.entity.AdminLog;
import com.campus.textbook.entity.Category;
import com.campus.textbook.entity.Report;
import com.campus.textbook.entity.Review;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.mapper.AdminLogMapper;
import com.campus.textbook.mapper.CategoryMapper;
import com.campus.textbook.mapper.OrderMapper;
import com.campus.textbook.mapper.ReportMapper;
import com.campus.textbook.mapper.ReviewMapper;
import com.campus.textbook.mapper.TextbookMapper;
import com.campus.textbook.mapper.UserMapper;
import com.campus.textbook.util.PasswordUtil;
import com.campus.textbook.vo.AdminLogVO;
import com.campus.textbook.vo.DashboardStats;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台服务：看板、审核、用户、评价、举报、分类与日志。
 */
@Service
public class AdminService {

    private static final List<String> CATEGORY_TYPES =
            List.of("COURSE", "EXAM", "COMPETITION", "TOOL", "OTHER");

    private final UserMapper userMapper;
    private final TextbookMapper textbookMapper;
    private final OrderMapper orderMapper;
    private final ReviewMapper reviewMapper;
    private final ReportMapper reportMapper;
    private final CategoryMapper categoryMapper;
    private final AdminLogMapper adminLogMapper;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final ReportService reportService;
    private final MessageService messageService;

    public AdminService(UserMapper userMapper, TextbookMapper textbookMapper,
                        OrderMapper orderMapper, ReviewMapper reviewMapper,
                        ReportMapper reportMapper, CategoryMapper categoryMapper,
                        AdminLogMapper adminLogMapper, OrderService orderService,
                        ReviewService reviewService, ReportService reportService,
                        MessageService messageService) {
        this.userMapper = userMapper;
        this.textbookMapper = textbookMapper;
        this.orderMapper = orderMapper;
        this.reviewMapper = reviewMapper;
        this.reportMapper = reportMapper;
        this.categoryMapper = categoryMapper;
        this.adminLogMapper = adminLogMapper;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.reportService = reportService;
        this.messageService = messageService;
    }

    /** 后台数据看板 */
    public DashboardStats dashboard() {
        DashboardStats stats = new DashboardStats();
        stats.setUserCount(count(userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getIsDeleted, 0))));
        stats.setStudentCount(count(userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getIsDeleted, 0).eq(User::getRole, "STUDENT"))));
        stats.setBookCount(count(textbookMapper.selectCount(Wrappers.<Textbook>lambdaQuery()
                .eq(Textbook::getIsDeleted, 0))));
        stats.setOnSaleCount(count(textbookMapper.selectCount(Wrappers.<Textbook>lambdaQuery()
                .eq(Textbook::getIsDeleted, 0).eq(Textbook::getAuditStatus, "APPROVED")
                .gt(Textbook::getStock, 0))));
        stats.setPendingAuditCount(count(textbookMapper.selectCount(Wrappers.<Textbook>lambdaQuery()
                .eq(Textbook::getIsDeleted, 0).eq(Textbook::getAuditStatus, "PENDING"))));
        stats.setOrderCount(orderMapper.selectCount(null));
        stats.setCompletedOrderCount(orderMapper.countByStatus("COMPLETED"));
        stats.setRevenue(orderMapper.sumCompletedAmount());
        stats.setPendingReportCount(count(reportMapper.selectCount(Wrappers.<Report>lambdaQuery()
                .eq(Report::getIsDeleted, 0).eq(Report::getStatus, "PENDING"))));
        stats.setReviewCount(count(reviewMapper.selectCount(Wrappers.<Review>lambdaQuery()
                .eq(Review::getIsDeleted, 0))));
        return stats;
    }

    /** 教材审核 */
    @Transactional(rollbackFor = Exception.class)
    public void auditBook(Long adminId, Long textbookId, boolean approved, String remark, String ip) {
        Textbook textbook = textbookMapper.selectById(textbookId);
        if (textbook == null) {
            throw new BusinessException("教材不存在");
        }
        if (approved && (textbook.getPrice() == null || textbook.getStock() == null)) {
            throw new BusinessException("教材价格或库存缺失，无法通过审核");
        }
        String status = approved ? "APPROVED" : "REJECTED";
        textbook.setAuditStatus(status);
        textbook.setAuditRemark(remark == null ? null : remark.trim());
        textbook.setAuditorId(adminId);
        textbook.setAuditTime(LocalDateTime.now());
        textbook.setUpdatedAt(LocalDateTime.now());
        textbookMapper.updateById(textbook);

        String content = approved
                ? "您发布的《" + textbook.getTitle() + "》已通过审核，现已上架。"
                : "您发布的《" + textbook.getTitle() + "》未通过审核。"
                  + (remark == null || remark.isBlank() ? "" : "原因：" + remark.trim());
        messageService.send(textbook.getSellerId(), adminId, "AUDIT",
                approved ? "教材审核通过" : "教材审核未通过", content, "TEXTBOOK", textbookId);
        log(adminId, "BOOK_AUDIT", "TEXTBOOK", textbookId, status + " " + textbook.getTitle(), ip);
    }

    /** 后台用户分页 */
    public PageResult<User> listUsers(String keyword, String role, String status, int page, int size) {
        Page<User> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<User> result = userMapper.pageUsers(p, blankToNull(keyword), blankToNull(role), blankToNull(status));
        for (User user : result.getRecords()) {
            user.setPassword(null);
        }
        return PageResult.of(result);
    }

    /** 启用 / 封禁用户 */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long adminId, Long userId, String status, String ip) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.isAdmin()) {
            throw new BusinessException("不能修改管理员账号状态");
        }
        if (adminId.equals(userId)) {
            throw new BusinessException("不能操作自己的账号");
        }
        String target = "BANNED".equalsIgnoreCase(status) ? "BANNED" : "ACTIVE";
        userMapper.updateStatus(userId, target);
        messageService.send(userId, adminId, "SYSTEM",
                "账号状态变更", "您的账号已被平台" + ("BANNED".equals(target) ? "封禁" : "恢复") + "。",
                "USER", userId);
        log(adminId, "USER_STATUS", "USER", userId, user.getUsername() + " -> " + target, ip);
    }

    /** 重置用户密码 */
    @Transactional(rollbackFor = Exception.class)
    public String resetPassword(Long adminId, Long userId, String newPassword, String ip) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.isAdmin() && !adminId.equals(userId)) {
            throw new BusinessException("不能重置其他管理员的密码");
        }
        String raw = newPassword == null || newPassword.isBlank() ? "123456" : newPassword.trim();
        if (raw.length() < 6) {
            throw new BusinessException("新密码至少 6 位");
        }
        userMapper.resetPassword(userId, PasswordUtil.encode(raw));
        messageService.send(userId, adminId, "SYSTEM",
                "密码已重置", "您的登录密码已被管理员重置，请尽快修改。", "USER", userId);
        log(adminId, "USER_RESET_PASSWORD", "USER", userId, user.getUsername(), ip);
        return raw;
    }

    /** 删除违规评价 */
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long adminId, Long reviewId, String ip) {
        Review review = reviewMapper.selectById(reviewId);
        reviewService.delete(reviewId);
        log(adminId, "REVIEW_DELETE", "REVIEW", reviewId,
                review == null ? null : "删除评价：" + review.getContent(), ip);
    }

    /** 处理举报 */
    @Transactional(rollbackFor = Exception.class)
    public void handleReport(Long adminId, Long reportId, String result, String remark, String ip) {
        reportService.handle(adminId, reportId, result, remark);
        log(adminId, "REPORT_HANDLE", "REPORT", reportId, result + " " + remark, ip);
    }

    /** 订单仲裁 */
    @Transactional(rollbackFor = Exception.class)
    public void arbitrateOrder(Long adminId, String orderNo, String action, String reason, String ip) {
        orderService.adminAct(adminId, orderNo, action, reason);
        log(adminId, "ORDER_ARBITRATE", "ORDER", null, orderNo + " " + action + " " + reason, ip);
    }

    /** 全部类别（含停用） */
    public List<Category> listCategories() {
        return categoryMapper.selectList(Wrappers.<Category>lambdaQuery()
                .eq(Category::getIsDeleted, 0)
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId));
    }

    /** 新增 / 编辑类别 */
    @Transactional(rollbackFor = Exception.class)
    public Long saveCategory(Long adminId, Category form, String ip) {
        if (form.getName() == null || form.getName().isBlank()) {
            throw new BusinessException("请填写类别名称");
        }
        String type = form.getType() == null ? "" : form.getType().trim().toUpperCase();
        if (!CATEGORY_TYPES.contains(type)) {
            throw new BusinessException("类别大类不正确");
        }
        Category category;
        boolean create = form.getId() == null;
        if (create) {
            category = new Category();
            category.setIsDeleted(0);
            category.setCreatedAt(LocalDateTime.now());
        } else {
            category = categoryMapper.selectById(form.getId());
            if (category == null) {
                throw new BusinessException("类别不存在");
            }
        }
        category.setName(form.getName().trim());
        category.setType(type);
        category.setSortOrder(form.getSortOrder() == null ? 0 : form.getSortOrder());
        category.setStatus(form.getStatus() == null ? 1 : form.getStatus());
        if (create) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
        log(adminId, create ? "CATEGORY_CREATE" : "CATEGORY_UPDATE", "CATEGORY",
                category.getId(), category.getName(), ip);
        return category.getId();
    }

    /** 删除类别（类别下仍有教材时禁止删除） */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long adminId, Long categoryId, String ip) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException("类别不存在");
        }
        Long used = textbookMapper.selectCount(Wrappers.<Textbook>lambdaQuery()
                .eq(Textbook::getCategoryId, categoryId)
                .eq(Textbook::getIsDeleted, 0));
        if (used != null && used > 0) {
            throw new BusinessException("该类别下仍有教材，无法删除");
        }
        categoryMapper.deleteById(categoryId);
        log(adminId, "CATEGORY_DELETE", "CATEGORY", categoryId, category.getName(), ip);
    }

    /** 管理日志分页 */
    public PageResult<AdminLogVO> listLogs(int page, int size) {
        Page<AdminLogVO> p = new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 50));
        IPage<AdminLogVO> result = adminLogMapper.pageAll(p);
        return PageResult.of(result);
    }

    /** 记录管理操作日志 */
    public void log(Long adminId, String action, String targetType, Long targetId, String detail, String ip) {
        AdminLog log = new AdminLog();
        log.setAdminId(adminId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        log.setIp(ip);
        log.setIsDeleted(0);
        log.setCreatedAt(LocalDateTime.now());
        adminLogMapper.insert(log);
    }

    private long count(Long value) {
        return value == null ? 0 : value;
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
