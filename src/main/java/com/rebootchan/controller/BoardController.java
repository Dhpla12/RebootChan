package com.rebootchan.controller;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.Board;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.domain.ReplyPost;
import com.rebootchan.domain.ThreadPost;
import com.rebootchan.repository.BoardRepository;
import com.rebootchan.repository.ReplyPostRepository;
import com.rebootchan.repository.ThreadPostRepository;
import com.rebootchan.service.ActorService;
import com.rebootchan.service.CurrentUserService;
import com.rebootchan.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class BoardController {

    private final BoardRepository boardRepository;
    private final ThreadPostRepository threadPostRepository;
    private final ReplyPostRepository replyPostRepository;
    private final ActorService actorService;
    private final CurrentUserService currentUserService;
    private final PostService postService;

    public BoardController(
        BoardRepository boardRepository,
        ThreadPostRepository threadPostRepository,
        ReplyPostRepository replyPostRepository,
        ActorService actorService,
        CurrentUserService currentUserService,
        PostService postService
    ) {
        this.boardRepository = boardRepository;
        this.threadPostRepository = threadPostRepository;
        this.replyPostRepository = replyPostRepository;
        this.actorService = actorService;
        this.currentUserService = currentUserService;
        this.postService = postService;
    }

    @GetMapping("/board/{slug}")
    public String board(@PathVariable String slug, Model model) {
        Board board = boardRepository.findBySlug(slug)
            .orElseThrow(() -> new IllegalArgumentException("Channel not found."));
        List<ThreadPost> threads = threadPostRepository.findTop100ByBoardAndStatusOrderByPinnedDescBumpedAtDesc(board, PostStatus.VISIBLE);
        model.addAttribute("board", board);
        model.addAttribute("threads", threads);
        model.addAttribute("currentUser", currentUserService.currentUser().orElse(null));
        return "board";
    }

    @PostMapping("/board/{slug}/threads")
    public String createThread(
        @PathVariable String slug,
        @RequestParam String title,
        @RequestParam String body,
        @RequestParam MultipartFile image,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            ThreadPost thread = postService.createThread(slug, actor, currentUserService.currentUser(), title, body, image);
            if (thread.getStatus() == PostStatus.VISIBLE) {
                redirectAttributes.addFlashAttribute("notice", "Thread posted.");
                return "redirect:/thread/" + thread.getId();
            }
            redirectAttributes.addFlashAttribute("notice", statusMessage(thread.getStatus()));
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/board/" + slug;
    }

    @GetMapping("/thread/{id}")
    public String thread(@PathVariable long id, Model model) {
        ThreadPost thread = threadPostRepository.findByIdAndStatus(id, PostStatus.VISIBLE)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        List<ReplyPost> replies = replyPostRepository.findByThreadAndStatusOrderByCreatedAtAsc(thread, PostStatus.VISIBLE);
        model.addAttribute("thread", thread);
        model.addAttribute("board", thread.getBoard());
        model.addAttribute("replies", replies);
        model.addAttribute("currentUser", currentUserService.currentUser().orElse(null));
        return "thread";
    }

    @PostMapping("/thread/{id}/replies")
    public String createReply(
        @PathVariable long id,
        @RequestParam String body,
        @RequestParam(required = false) MultipartFile image,
        HttpServletRequest request,
        HttpServletResponse response,
        RedirectAttributes redirectAttributes
    ) {
        Actor actor = actorService.currentActor(request, response);
        try {
            ReplyPost reply = postService.createReply(id, actor, currentUserService.currentUser(), body, image);
            redirectAttributes.addFlashAttribute("notice", reply.getStatus() == PostStatus.VISIBLE ? "Reply posted." : statusMessage(reply.getStatus()));
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/thread/" + id;
    }

    private String statusMessage(PostStatus status) {
        return switch (status) {
            case VISIBLE -> "Posted.";
            case QUEUED -> "Queued for moderator review before it becomes public.";
            case REMOVED -> "AutoMod rejected the post.";
        };
    }
}
