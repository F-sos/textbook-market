package com.campus.textbook.controller;

import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.OrderStatus;
import com.campus.textbook.dto.CreateOrderDTO;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.service.FavoriteService;
import com.campus.textbook.service.OrderService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.OrderVO;
import com.campus.textbook.vo.TextbookDetailVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 订单控制器：下单、订单列表、详情与状态操作。
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final TextbookService textbookService;
    private final FavoriteService favoriteService;

    public OrderController(OrderService orderService, TextbookService textbookService,
                           FavoriteService favoriteService) {
        this.orderService = orderService;
        this.textbookService = textbookService;
        this.favoriteService = favoriteService;
    }

    /** 我的订单 */
    @GetMapping
    public String list(@RequestParam(required = false) String role,
                       @RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Long userId = UserContext.requireUser().getId();
        PageResult<OrderVO> result = orderService.listMine(userId, role, status, page, size);
        model.addAttribute("page", result);
        model.addAttribute("role", role == null || role.isBlank() ? "all" : role);
        model.addAttribute("status", status);
        model.addAttribute("statuses", List.of(OrderStatus.values()));
        model.addAttribute("baseUrl", buildBaseUrl(role, status));
        model.addAttribute("current", "orders");
        return "order/list";
    }

    /** 下单确认页 */
    @GetMapping({"/confirm", "/new"})
    public String confirm(@RequestParam Long bookId, Model model, HttpSession session) {
        User user = UserContext.requireUser();
        TextbookDetailVO detail = textbookService.getDetail(bookId, user.getId(), false);
        Textbook textbook = detail.getTextbook();
        if (user.getId().equals(textbook.getSellerId())) {
            session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "不能购买自己发布的教材");
            return "redirect:/books/" + bookId;
        }
        if (textbook.getStock() == null || textbook.getStock() <= 0) {
            session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "该教材暂时缺货");
            return "redirect:/books/" + bookId;
        }

        CreateOrderDTO form = new CreateOrderDTO();
        form.setTextbookId(bookId);
        form.setQuantity(1);
        form.setTradeMethod(textbook.getTradeMethod() == null ? "PICKUP" : textbook.getTradeMethod());
        form.setReceiverName(user.getRealName());
        form.setReceiverPhone(user.getPhone());
        model.addAttribute("form", form);
        model.addAttribute("detail", detail);
        model.addAttribute("favorited", favoriteService.isFavorited(user.getId(), bookId));
        model.addAttribute("current", "orders");
        return "order/checkout";
    }

    /** 提交订单 */
    @PostMapping
    public String create(@Valid @ModelAttribute("form") CreateOrderDTO form,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model) {
        User user = UserContext.requireUser();
        if (bindingResult.hasErrors()) {
            model.addAttribute("detail", textbookService.getDetail(form.getTextbookId(), user.getId(), false));
            model.addAttribute("favorited", favoriteService.isFavorited(user.getId(), form.getTextbookId()));
            model.addAttribute("current", "orders");
            return "order/checkout";
        }
        String orderNo = orderService.create(user.getId(), form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "下单成功，等待卖家确认");
        return "redirect:/orders/" + orderNo;
    }

    /** 订单详情 */
    @GetMapping("/{orderNo}")
    public String detail(@PathVariable String orderNo, Model model) {
        User user = UserContext.requireUser();
        OrderVO order = orderService.detail(orderNo, user.getId(), user.isAdmin());
        model.addAttribute("order", order);
        model.addAttribute("isBuyer", user.getId().equals(order.getBuyerId()));
        model.addAttribute("isSeller", user.getId().equals(order.getSellerId()));
        model.addAttribute("current", "orders");
        return "order/detail";
    }

    /** 买家 / 卖家订单操作 */
    @PostMapping("/{orderNo}/action")
    public String action(@PathVariable String orderNo,
                         @RequestParam String action,
                         @RequestParam(required = false) String reason,
                         HttpSession session) {
        Long userId = UserContext.requireUser().getId();
        orderService.act(userId, orderNo, action, reason);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "操作成功");
        return "redirect:/orders/" + orderNo;
    }

    private String buildBaseUrl(String role, String status) {
        StringBuilder sb = new StringBuilder("/orders?");
        if (role != null && !role.isBlank() && !"all".equals(role)) {
            sb.append("role=").append(role).append('&');
        }
        if (status != null && !status.isBlank()) {
            sb.append("status=").append(status).append('&');
        }
        if (sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }
}
