package com.rebootchan.controller;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.AutoModRule;
import com.rebootchan.domain.AutoModRuleType;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.BoardRequestStatus;
import com.rebootchan.domain.BoardStatus;
import com.rebootchan.domain.ModerationAction;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.domain.ReportStatus;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.ActorRepository;
import com.rebootchan.repository.AuditLogRepository;
import com.rebootchan.repository.AutoModRuleRepository;
import com.rebootchan.repository.BoardRepository;
import com.rebootchan.repository.BoardRequestRepository;
import com.rebootchan.repository.ReplyPostRepository;
import com.rebootchan.repository.ReportRepository;
import com.rebootchan.repository.ThreadPostRepository;
import com.rebootchan.service.BanService;
import com.rebootchan.service.BoardRequestService;
import com.rebootchan.service.CurrentUserService;
import com.rebootchan.service.PostService;
import com.rebootchan.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;

@Controller
public class AdminController {

    private final ThreadPostRepository threadPostRepository;
    private final ReplyPostRepository replyPostRepository;
    private final ReportRepository reportRepository;
    private final BoardRequestRepository boardRequestRepository;
    private final BoardRepository boardRepository;
    private final AutoModRuleRepository autoModRuleRepository;
    private final AuditLogRepository auditLogRepository;
    private final ActorRepository actorRepository;
    private final CurrentUserService currentUserService;
    private final PostService postService;
    private final ReportService reportService;
    private final BoardRequestService boardRequestService;
    private final BanService banService;

    public AdminController(
        ThreadPostRepository threadPostRepository,
        ReplyPostRepository replyPostRepository,
        ReportRepository reportRepository,
        BoardRequestRepository boardRequestRepository,
        BoardRepository boardRepository,
        AutoModRuleRepository autoModRuleRepository,
        AuditLogRepository auditLogRepository,
        ActorRepository actorRepository,
        CurrentUserService currentUserService,
        PostService postService,
        ReportService reportService,
        BoardRequestService boardRequestService,
        BanService banService
    ) {
        this.threadPostRepository = threadPostRepository;
        this.replyPostRepository = replyPostRepository;
        this.reportRepository = reportRepository;
        this.boardRequestRepository = boardRequestRepository;
        this.boardRepository = boardRepository;
        this.autoModRuleRepository = autoModRuleRepository;
        this.auditLogRepository = auditLogRepository;
        this.actorRepository = actorRepository;
        this.currentUserService = currentUserService;
        this.postService = postService;
        this.reportService = reportService;
        this.boardRequestService = boardRequestService;
        this.banService = banService;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("pendingThreads", threadPostRepository.findTop100ByStatusOrderByCreatedAtAsc(PostStatus.QUEUED));
        model.addAttribute("pendingReplies", replyPostRepository.findTop100ByStatusOrderByCreatedAtAsc(PostStatus.QUEUED));
        model.addAttribute("reports", reportRepository.findByStatusOrderByCreatedAtAsc(ReportStatus.PENDING));
        model.addAttribute("boardRequests", boardRequestRepository.findByStatusOrderByCreatedAtAsc(BoardRequestStatus.PENDING));
        model.addAttribute("boards", boardRepository.findAllByOrderBySlugAsc());
        model.addAttribute("rules", autoModRuleRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("auditLogs", auditLogRepository.findTop80ByOrderByCreatedAtDesc());
        model.addAttribute("ruleTypes", AutoModRuleType.values());
        model.addAttribute("actions", ModerationAction.values());
        model.addAttribute("boardStatuses", BoardStatus.values());
        model.addAttribute("currentUser", currentUser());
        return "admin/dashboard";
    }

    @PostMapping("/admin/thread/{id}/approve")
    public String approveThread(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            postService.approveThread(id, currentUser());
            redirectAttributes.addFlashAttribute("notice", "Thread approved.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/thread/{id}/remove")
    public String removeThread(@PathVariable long id, @RequestParam String reason, RedirectAttributes redirectAttributes) {
        try {
            postService.removeThread(id, currentUser(), reason);
            redirectAttributes.addFlashAttribute("notice", "Thread removed.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/thread/{id}/toggle-lock")
    public String toggleThreadLock(@PathVariable long id) {
        postService.toggleThreadLock(id, currentUser());
        return "redirect:/admin";
    }

    @PostMapping("/admin/thread/{id}/toggle-pin")
    public String toggleThreadPin(@PathVariable long id) {
        postService.toggleThreadPin(id, currentUser());
        return "redirect:/admin";
    }

    @PostMapping("/admin/reply/{id}/approve")
    public String approveReply(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            postService.approveReply(id, currentUser());
            redirectAttributes.addFlashAttribute("notice", "Reply approved.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/reply/{id}/remove")
    public String removeReply(@PathVariable long id, @RequestParam String reason, RedirectAttributes redirectAttributes) {
        try {
            postService.removeReply(id, currentUser(), reason);
            redirectAttributes.addFlashAttribute("notice", "Reply removed.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/report/{id}/resolve")
    public String resolveReport(@PathVariable long id, @RequestParam boolean actioned, @RequestParam String note) {
        reportService.resolve(id, currentUser(), actioned, note);
        return "redirect:/admin";
    }

    @PostMapping("/admin/ban")
    public String ban(
        @RequestParam long actorId,
        @RequestParam(required = false) Long boardId,
        @RequestParam(defaultValue = "24") long hours,
        @RequestParam String reason,
        RedirectAttributes redirectAttributes
    ) {
        try {
            Actor actor = actorRepository.findById(actorId).orElseThrow(() -> new IllegalArgumentException("Actor not found."));
            Board board = boardId == null ? null : boardRepository.findById(boardId).orElse(null);
            banService.ban(actor, board, reason, Duration.ofHours(Math.max(1, hours)), currentUser());
            redirectAttributes.addFlashAttribute("notice", "Anonymous identity banned.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/board-request/{id}/approve")
    public String approveBoardRequest(@PathVariable long id, @RequestParam(required = false) String comment, RedirectAttributes redirectAttributes) {
        try {
            Board board = boardRequestService.approve(id, currentUser(), comment);
            redirectAttributes.addFlashAttribute("notice", "Created /" + board.getSlug() + "/.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/board-request/{id}/reject")
    public String rejectBoardRequest(@PathVariable long id, @RequestParam(required = false) String comment, RedirectAttributes redirectAttributes) {
        try {
            boardRequestService.reject(id, currentUser(), comment);
            redirectAttributes.addFlashAttribute("notice", "Channel request rejected.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/rules")
    public String createRule(
        @RequestParam(required = false) Long boardId,
        @RequestParam String name,
        @RequestParam AutoModRuleType type,
        @RequestParam String pattern,
        @RequestParam ModerationAction action,
        @RequestParam String reason,
        @RequestParam(defaultValue = "50") int severity
    ) {
        AutoModRule rule = new AutoModRule();
        if (boardId != null) {
            boardRepository.findById(boardId).ifPresent(rule::setBoard);
        }
        rule.setName(name);
        rule.setType(type);
        rule.setPattern(pattern);
        rule.setAction(action);
        rule.setReason(reason);
        rule.setSeverity(severity);
        autoModRuleRepository.save(rule);
        return "redirect:/admin";
    }

    @PostMapping("/admin/rules/{id}/toggle")
    public String toggleRule(@PathVariable long id) {
        autoModRuleRepository.findById(id).ifPresent(rule -> {
            rule.setEnabled(!rule.isEnabled());
            autoModRuleRepository.save(rule);
        });
        return "redirect:/admin";
    }

    @PostMapping("/admin/rules/{id}/delete")
    public String deleteRule(@PathVariable long id) {
        autoModRuleRepository.deleteById(id);
        return "redirect:/admin";
    }

    @PostMapping("/admin/boards/{id}/settings")
    public String updateBoard(
        @PathVariable long id,
        @RequestParam String description,
        @RequestParam String rules,
        @RequestParam BoardStatus status,
        @RequestParam(defaultValue = "500") int bumpLimit,
        @RequestParam(required = false) boolean requiresMediaReview,
        @RequestParam(required = false) boolean locked
    ) {
        boardRepository.findById(id).ifPresent(board -> {
            board.setDescription(description);
            board.setRules(rules);
            board.setStatus(status);
            board.setBumpLimit(Math.max(50, bumpLimit));
            board.setRequiresMediaReview(requiresMediaReview);
            board.setLocked(locked);
            boardRepository.save(board);
        });
        return "redirect:/admin";
    }

    private UserAccount currentUser() {
        return currentUserService.currentUser().orElseThrow(() -> new IllegalStateException("Not logged in."));
    }
}
