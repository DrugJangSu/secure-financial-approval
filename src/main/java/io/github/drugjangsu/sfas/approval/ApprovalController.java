package io.github.drugjangsu.sfas.approval;

import io.github.drugjangsu.sfas.actor.CurrentActorProvider;
import io.github.drugjangsu.sfas.expenditure.ExpenditureResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ExpenditureResponse approve(@PathVariable Long id) {
        Long actorId = currentActorProvider.currentActorId();
        return approvalService.approve(actorId, id);
    }
}