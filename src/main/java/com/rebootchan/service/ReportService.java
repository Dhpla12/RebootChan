package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.domain.PostStatus;
import com.rebootchan.domain.ReplyPost;
import com.rebootchan.domain.Report;
import com.rebootchan.domain.ReportReason;
import com.rebootchan.domain.ReportStatus;
import com.rebootchan.domain.ReportTargetType;
import com.rebootchan.domain.ThreadPost;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.ReplyPostRepository;
import com.rebootchan.repository.ReportRepository;
import com.rebootchan.repository.ThreadPostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final ThreadPostRepository threadPostRepository;
    private final ReplyPostRepository replyPostRepository;
    private final AuditLogService auditLogService;

    public ReportService(
        ReportRepository reportRepository,
        ThreadPostRepository threadPostRepository,
        ReplyPostRepository replyPostRepository,
        AuditLogService auditLogService
    ) {
        this.reportRepository = reportRepository;
        this.threadPostRepository = threadPostRepository;
        this.replyPostRepository = replyPostRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Report reportThread(Actor reporter, long threadId, ReportReason reason, String details) {
        ThreadPost thread = threadPostRepository.findByIdAndStatus(threadId, PostStatus.VISIBLE)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        Report report = baseReport(reporter, reason, details);
        report.setTargetType(ReportTargetType.THREAD);
        report.setThreadPost(thread);
        report.setTargetActor(thread.getActor());
        report.setTargetPublicAnonId(thread.getPublicAnonId());
        return reportRepository.save(report);
    }

    @Transactional
    public Report reportReply(Actor reporter, long replyId, ReportReason reason, String details) {
        ReplyPost reply = replyPostRepository.findByIdAndStatus(replyId, PostStatus.VISIBLE)
            .orElseThrow(() -> new IllegalArgumentException("Reply not found."));
        Report report = baseReport(reporter, reason, details);
        report.setTargetType(ReportTargetType.REPLY);
        report.setReplyPost(reply);
        report.setThreadPost(reply.getThread());
        report.setTargetActor(reply.getActor());
        report.setTargetPublicAnonId(reply.getPublicAnonId());
        return reportRepository.save(report);
    }

    @Transactional
    public Report reportAnonId(Actor reporter, long threadId, String anonId, ReportReason reason, String details) {
        ThreadPost thread = threadPostRepository.findByIdAndStatus(threadId, PostStatus.VISIBLE)
            .orElseThrow(() -> new IllegalArgumentException("Thread not found."));
        Actor target = null;
        if (thread.getPublicAnonId().equalsIgnoreCase(anonId)) {
            target = thread.getActor();
        }
        if (target == null) {
            target = replyPostRepository.findByThreadAndStatusOrderByCreatedAtAsc(thread, PostStatus.VISIBLE).stream()
                .filter(reply -> reply.getPublicAnonId().equalsIgnoreCase(anonId))
                .map(ReplyPost::getActor)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Anonymous ID not found in this thread."));
        }

        Report report = baseReport(reporter, reason, details);
        report.setTargetType(ReportTargetType.ANON_ID);
        report.setThreadPost(thread);
        report.setTargetActor(target);
        report.setTargetPublicAnonId(anonId.toUpperCase());
        return reportRepository.save(report);
    }

    @Transactional
    public void resolve(long reportId, UserAccount moderator, boolean actioned, String note) {
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new IllegalArgumentException("Report not found."));
        report.setStatus(actioned ? ReportStatus.ACTIONED : ReportStatus.DISMISSED);
        report.setResolver(moderator);
        report.setResolutionNote(note);
        report.setResolvedAt(Instant.now());
        reportRepository.save(report);
        auditLogService.log(moderator, null, actioned ? "REPORT_ACTIONED" : "REPORT_DISMISSED", "Report", String.valueOf(reportId), note == null ? "" : note);
    }

    private Report baseReport(Actor reporter, ReportReason reason, String details) {
        if (reason == null) {
            throw new IllegalArgumentException("Report reason is required.");
        }
        Report report = new Report();
        report.setReporter(reporter);
        report.setReason(reason);
        report.setDetails(details == null || details.isBlank() ? "No extra details provided." : details.trim());
        return report;
    }
}
