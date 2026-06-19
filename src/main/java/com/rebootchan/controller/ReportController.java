package com.rebootchan.controller;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.ReportReason;
import com.rebootchan.service.ActorService;
import com.rebootchan.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReportController {

    private final ActorService actorService;
    private final ReportService reportService;

    public ReportController(ActorService actorService, ReportService reportService) {
        this.actorService = actorService;
        this.reportService = reportService;
    }

    @GetMapping("/report/thread/{id}")
    public String reportThreadForm(@PathVariable long id, Model model) {
        model.addAttribute("targetType", "thread");
        model.addAttribute("targetId", id);
        model.addAttribute("reasons", ReportReason.values());
        model.addAttribute("postUrl", "/report/thread/" + id);
        return "report";
    }

    @PostMapping("/report/thread/{id}")
    public String reportThread(
        @PathVariable long id,
        @RequestParam ReportReason reason,
        @RequestParam String details,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            reportService.reportThread(actor, id, reason, details);
            redirectAttributes.addFlashAttribute("notice", "Report sent to moderators.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/thread/" + id;
    }

    @GetMapping("/report/reply/{id}")
    public String reportReplyForm(@PathVariable long id, Model model) {
        model.addAttribute("targetType", "reply");
        model.addAttribute("targetId", id);
        model.addAttribute("reasons", ReportReason.values());
        model.addAttribute("postUrl", "/report/reply/" + id);
        return "report";
    }

    @PostMapping("/report/reply/{id}")
    public String reportReply(
        @PathVariable long id,
        @RequestParam ReportReason reason,
        @RequestParam String details,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            var report = reportService.reportReply(actor, id, reason, details);
            redirectAttributes.addFlashAttribute("notice", "Report sent to moderators.");
            return "redirect:/thread/" + report.getThreadPost().getId();
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/report/anon/{threadId}/{anonId}")
    public String reportAnonForm(@PathVariable long threadId, @PathVariable String anonId, Model model) {
        model.addAttribute("targetType", "anonymous ID " + anonId);
        model.addAttribute("targetId", threadId);
        model.addAttribute("reasons", ReportReason.values());
        model.addAttribute("postUrl", "/report/anon/" + threadId + "/" + anonId);
        return "report";
    }

    @PostMapping("/report/anon/{threadId}/{anonId}")
    public String reportAnon(
        @PathVariable long threadId,
        @PathVariable String anonId,
        @RequestParam ReportReason reason,
        @RequestParam String details,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            reportService.reportAnonId(actor, threadId, anonId, reason, details);
            redirectAttributes.addFlashAttribute("notice", "Anonymous ID report sent to moderators.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/thread/" + threadId;
    }
}
