package com.campus.textbook.controller;

import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.OrderStatus;
import com.campus.textbook.dto.TextbookQueryDTO;
import com.campus.textbook.entity.Category;
import com.campus.textbook.entity.User;
import com.campus.textbook.service.AdminService;
import com.campus.textbook.service.OrderService;
import com.campus.textbook.service.ReportService;
import com.campus.textbook.service.ReviewService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.AdminLogVO;
import com.campus.textbook.vo.OrderVO;
import com.campus.textbook.vo.ReportVO;
import com.campus.textbook.vo.ReviewVO;
import com.campus.textbook.vo.TextbookListVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 管理后台控制器。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;
    private final ReportService reportService;
    private final ReviewService reviewService;
    private final TextbookService textbookService;

    public AdminController(AdminService adminService, OrderService orderService,
                           ReportService reportService, ReviewService reviewService,
                           TextbookService textbookService) {
        this.adminService = adminService;
        this.orderService = orderService;
        this.reportService = reportService;
        this.reviewService = reviewService;
        this.textbookService = textbookService;
    }

    /** 数据看板 */
    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.dashboard());
        model.addAttribute("recentOrders", orderService.listRecent(5));

        TextbookQueryDTO pending = new TextbookQueryDTO();
        pending.setAuditStatus("PENDING");
        pending.setPage(1);
        pending.setSize(5);
        PageResult<TextbookListVO> pendingBooks = textbookService.pageQuery(pending);
        model.addAttribute("pendingBooks", pendingBooks.getList());
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "dashboard");
        return "admin/dashboard";
    }

    /** 教材审核列表 */
    @GetMapping("/books")
    public String books(@ModelAttribute("query") TextbookQueryDTO query, Model model) {
        PageResult<TextbookListVO> result = textbookService.pageQuery(query);
        model.addAttribute("page", result);
        model.addAttribute("query", query);
        model.addAttribute("baseUrl", "/admin/books?" + buildBookQuery(query));
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "books");
        return "admin/books";
    }

    /** 审核教材 */
    @PostMapping("/books/{id}/audit")
    public String audit(@PathVariable Long id,
                        @RequestParam boolean approved,
                        @RequestParam(required = false) String remark,
                        HttpServletRequest request,
                        HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.auditBook(adminId, id, approved, remark, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, approved ? "已审核通过" : "已驳回");
        return "redirect:/admin/books?auditStatus=PENDING";
    }

    /** 订单列表 */
    @GetMapping("/orders")
    public String orders(@RequestParam(required = false) String status,
                         @RequestParam(required = false) String keyword,
                         @RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        PageResult<OrderVO> result = orderService.listAll(status, keyword, page, size);
        model.addAttribute("page", result);
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("statuses", List.of(OrderStatus.values()));
        model.addAttribute("baseUrl", "/admin/orders?" + buildOrderQuery(status, keyword));
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "orders");
        return "admin/orders";
    }

    /** 订单仲裁 */
    @PostMapping("/orders/{orderNo}/action")
    public String orderAction(@PathVariable String orderNo,
                              @RequestParam String action,
                              @RequestParam(required = false) String reason,
                              HttpServletRequest request,
                              HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.arbitrateOrder(adminId, orderNo, action, reason, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "订单已处理");
        return "redirect:/admin/orders";
    }

    /** 用户管理 */
    @GetMapping("/users")
    public String users(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String role,
                        @RequestParam(required = false) String status,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int size,
                        Model model) {
        PageResult<User> result = adminService.listUsers(keyword, role, status, page, size);
        model.addAttribute("page", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        model.addAttribute("status", status);
        model.addAttribute("baseUrl", "/admin/users?" + buildUserQuery(keyword, role, status));
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "users");
        return "admin/users";
    }

    /** 启用 / 封禁用户 */
    @PostMapping("/users/{id}/status")
    public String userStatus(@PathVariable Long id,
                             @RequestParam String status,
                             HttpServletRequest request,
                             HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.updateUserStatus(adminId, id, status, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "用户状态已更新");
        return "redirect:/admin/users";
    }

    /** 重置密码 */
    @PostMapping("/users/{id}/reset-password")
    public String resetPassword(@PathVariable Long id,
                                @RequestParam(required = false) String password,
                                HttpServletRequest request,
                                HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        String raw = adminService.resetPassword(adminId, id, password, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "密码已重置为：" + raw);
        return "redirect:/admin/users";
    }

    /** 评价管理 */
    @GetMapping("/reviews")
    public String reviews(@RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "15") int size,
                          Model model) {
        PageResult<ReviewVO> result = reviewService.listAll(keyword, page, size);
        model.addAttribute("page", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("baseUrl", "/admin/reviews?" + buildKeywordQuery(keyword));
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "reviews");
        return "admin/reviews";
    }

    /** 删除违规评价 */
    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable Long id,
                               HttpServletRequest request,
                               HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.deleteReview(adminId, id, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "评价已删除");
        return "redirect:/admin/reviews";
    }

    /** 举报管理 */
    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "15") int size,
                          Model model) {
        PageResult<ReportVO> result = reportService.listAll(status, page, size);
        model.addAttribute("page", result);
        model.addAttribute("status", status);
        model.addAttribute("baseUrl", "/admin/reports?" + buildStatusQuery(status));
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "reports");
        return "admin/reports";
    }

    /** 处理举报 */
    @PostMapping("/reports/{id}/handle")
    public String handleReport(@PathVariable Long id,
                               @RequestParam String result,
                               @RequestParam(required = false) String remark,
                               HttpServletRequest request,
                               HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.handleReport(adminId, id, result, remark, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "举报已处理");
        return "redirect:/admin/reports?status=PENDING";
    }

    /** 分类管理 */
    @GetMapping("/categories")
    public String categories(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("categories", adminService.listCategories());
        model.addAttribute("editCategory", editId == null ? new Category() : findCategory(editId));
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "categories");
        return "admin/categories";
    }

    /** 保存分类 */
    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category,
                               HttpServletRequest request,
                               HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.saveCategory(adminId, category, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "分类已保存");
        return "redirect:/admin/categories";
    }

    /** 删除分类 */
    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id,
                                 HttpServletRequest request,
                                 HttpSession session) {
        Long adminId = UserContext.requireAdmin().getId();
        adminService.deleteCategory(adminId, id, request.getRemoteAddr());
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "分类已删除");
        return "redirect:/admin/categories";
    }

    /** 操作日志 */
    @GetMapping("/logs")
    public String logs(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        PageResult<AdminLogVO> result = adminService.listLogs(page, size);
        model.addAttribute("page", result);
        model.addAttribute("baseUrl", "/admin/logs?");
        model.addAttribute("current", "admin");
        model.addAttribute("adminTab", "logs");
        return "admin/logs";
    }

    private Category findCategory(Long id) {
        for (Category category : adminService.listCategories()) {
            if (category.getId().equals(id)) {
                return category;
            }
        }
        Category empty = new Category();
        empty.setId(id);
        return empty;
    }

    private String buildBookQuery(TextbookQueryDTO query) {
        StringBuilder sb = new StringBuilder();
        append(sb, "keyword", query.getKeywordTrimmed());
        append(sb, "auditStatus", query.getAuditStatus());
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private String buildOrderQuery(String status, String keyword) {
        StringBuilder sb = new StringBuilder();
        append(sb, "status", status);
        append(sb, "keyword", keyword);
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private String buildUserQuery(String keyword, String role, String status) {
        StringBuilder sb = new StringBuilder();
        append(sb, "keyword", keyword);
        append(sb, "role", role);
        append(sb, "status", status);
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private String buildKeywordQuery(String keyword) {
        StringBuilder sb = new StringBuilder();
        append(sb, "keyword", keyword);
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private String buildStatusQuery(String status) {
        StringBuilder sb = new StringBuilder();
        append(sb, "status", status);
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private void append(StringBuilder sb, String name, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        sb.append(name).append('=')
          .append(URLEncoder.encode(value.trim(), StandardCharsets.UTF_8))
          .append('&');
    }
}
