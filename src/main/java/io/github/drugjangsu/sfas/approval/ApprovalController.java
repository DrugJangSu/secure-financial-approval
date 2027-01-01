package io.github.drugjangsu.sfas.approval;

import jakarta.validation.Valid;
import io.github.drugjangsu.sfas.actor.CurrentActorProvider;
import io.github.drugjangsu.sfas.expenditure.ExpenditureResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/requests")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final CurrentActorProvider currentActorProvider;

    public ApprovalController(ApprovalService approvalService,
                              CurrentActorProvider currentActorProvider) {
        this.approvalService = approvalService;
        this.currentActorProvider = currentActorProvider;
    }

    @PostMapping("/{id}/approve")
    public ExpenditureResponse approve(@PathVariable Long id,
                                       @Valid @RequestBody(required = false) ApproveRequest body) {
        Long actorId = currentActorProvider.currentActorId();
        String comment = (body == null) ? null : body.comment();
        return approvalService.approve(actorId, id, comment);
    }

    @PostMapping("/{id}/reject")
    public ExpenditureResponse reject(@PathVariable Long id, @Valid @RequestBody RejectRequest body) {
        Long actorId = currentActorProvider.currentActorId();
        return approvalService.reject(actorId, id, body.comment());
    }
}