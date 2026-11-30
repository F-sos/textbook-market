package com.campus.textbook.controller;

import com.campus.textbook.common.GlobalExceptionHandler;
import com.campus.textbook.common.PageResult;
import com.campus.textbook.dto.ReportCreateDTO;
import com.campus.textbook.entity.Textbook;
import com.campus.textbook.service.ReportService;
import com.campus.textbook.service.TextbookService;
import com.campus.textbook.util.UserContext;
import com.campus.textbook.vo.ReportVO;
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
 * 举报控制器：提交举报、我提交的举报。
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final TextbookService textbookService;

    public ReportController(ReportService reportService, TextbookService textbookService) {
        this.reportService = reportService;
        this.textbookService = textbookService;
    }

    /** 举报表单 */
    @GetMapping("/new")
    public String form(@RequestParam(required = false) String targetType,
                       @RequestParam(required = false) Long targetId,
                       Model model) {
        UserContext.requireUser();
        ReportCreateDTO form = new ReportCreateDTO();
        form.setTargetType(targetType == null ? "TEXTBOOK" : targetType.toUpperCase());
        form.setTargetId(targetId);
        model.addAttribute("form", form);
        model.addAttribute("targetTypeDesc", targetDesc(form.getTargetType()));
        if (targetId != null && "TEXTBOOK".equals(form.getTargetType())) {
            Textbook textbook = textbookService.getEntityById(targetId);
            model.addAttribute("targetTitle", textbook == null ? "教材 #" + targetId : textbook.getTitle());
        }
        model.addAttribute("current", "reports");
        return "report/form";
    }

    /** 提交举报 */
    @PostMapping
    public String create(@Valid @ModelAttribute("form") ReportCreateDTO form,
                         BindingResult bindingResult,
                         HttpSession session,
                         Model model) {
        UserContext.requireUser();
        if (bindingResult.hasErrors()) {
            model.addAttribute("targetTypeDesc", targetDesc(form.getTargetType()));
            model.addAttribute("current", "reports");
            return "report/form";
        }
        reportService.create(UserContext.getUserId(), form);
        session.setAttribute(GlobalExceptionHandler.FLASH_MESSAGE, "举报已提交，平台会尽快核实处理");
        return "redirect:/reports";
    }

    /** 我提交的举报 */
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        Long userId = UserContext.requireUser().getId();
        PageResult<ReportVO> result = reportService.listMine(userId, page, size);
        model.addAttribute("page", result);
        model.addAttribute("baseUrl", "/reports?");
        model.addAttribute("current", "reports");
        return "report/list";
    }

    private String targetDesc(String type) {
        if (type == null) {
            return "举报对象";
        }
        return switch (type.toUpperCase()) {
            case "TEXTBOOK" -> "教材";
            case "USER" -> "用户";
            case "REVIEW" -> "评价";
            default -> "举报对象";
        };
    }
}
