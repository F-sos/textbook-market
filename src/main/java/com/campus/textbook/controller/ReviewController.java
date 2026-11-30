package com.campus.textbook.controller;

import com.campus.textbook.common.BusinessException;
import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.common.enums.OrderStatus;
import com.campus.textbook.dto.ReviewCreateDTO;
import com.campus.textbook.entity.Order;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.entity.User;
import com.campus.textbook.service.OrderService;
import com.campus.textbook.service.ReviewService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.service.UserService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.ReviewVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 评价控制器：提交评价、我发出的 / 收到的评价。
 */
@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final OrderService orderService;
    private final TextbookService textbookService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, OrderService orderService,
                            TextbookService textbookService, UserService userService) {
        this.reviewService = reviewService;
        this.orderService = orderService;
        this.textbookService = textbookService;
        this.userService = userService;
    }

    /** 评价列表 */
    @GetMapping
    public String list(@RequestParam(defaultValue = "received") String tab,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Long userId = UserContext.requireUser().getId();
        boolean sent = "sent".equalsIgnoreCase(tab);
        PageResult<ReviewVO> result = sent
                ? reviewService.listMine(userId, page, size)
                : reviewService.listReceived(userId, page, size);
        model.addAttribute("page", result);
        model.addAttribute("tab", sent ? "sent" : "received");
        model.addAttribute("baseUrl", "/reviews?tab=" + (sent ? "sent" : "received"));
        model.addAttribute("current", "reviews");
        return "review/list";
    }

    /** 评价表单 */
    @GetMapping("/new")
    public String form(@RequestParam Long orderId, Model model) {
        User user = UserContext.requireUser();
        fillOrderModel(orderId, user, model);
        model.addAttribute("form", new ReviewCreateDTO());
        model.addAttribute("current", "reviews");
        return "review/form";
    }

    /** 提交评价 */
    @PostMapping
    public String create(@Valid @ModelAttribute("form") ReviewCreateDTO form,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model) {
        User user = UserContext.requireUser();
        if (bindingResult.hasErrors()) {
            fillOrderModel(form.getOrderId(), user, model);
            model.addAttribute("current", "reviews");
            return "review/form";
        }
        reviewService.create(user.getId(), form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "评价提交成功，感谢您的反馈");
        return "redirect:/reviews?tab=sent";
    }

    private void fillOrderModel(Long orderId, User user, Model model) {
        Order order = orderService.getForParticipant(orderId, user.getId(), false);
        if (OrderStatus.of(order.getStatus()) != OrderStatus.COMPLETED) {
            throw new BusinessException("交易完成后才能评价");
        }
        if (reviewService.hasReviewed(orderId, user.getId())) {
            throw new BusinessException("您已评价过该订单");
        }
        Textbook textbook = textbookService.getEntityById(order.getTextbookId());
        Long otherId = order.isBuyer(user.getId()) ? order.getSellerId() : order.getBuyerId();
        User other = userService.getById(otherId);

        model.addAttribute("order", order);
        model.addAttribute("textbook", textbook);
        model.addAttribute("otherName", other == null ? "对方" : other.getRealName());
        model.addAttribute("isBuyer", order.isBuyer(user.getId()));
    }
}
