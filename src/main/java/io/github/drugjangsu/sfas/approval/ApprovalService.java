package io.github.drugjangsu.sfas.approval;

import io.github.drugjangsu.sfas.expenditure.ExpenditureRequest;
import io.github.drugjangsu.sfas.expenditure.ExpenditureRequestRepository;
import io.github.drugjangsu.sfas.expenditure.ExpenditureResponse;
import io.github.drugjangsu.sfas.expenditure.RequestNotFoundException;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalService {

    private final ExpenditureRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ApprovalDecisionRepository decisionRepository;

    public ApprovalService(ExpenditureRequestRepository requestRepository,
                           UserRepository userRepository,
                           ApprovalDecisionRepository decisionRepository) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.decisionRepository = decisionRepository;
    }

    @Transactional
    public ExpenditureResponse approve(Long actorId, Long requestId, String comment) {
        // M5에서 "승인자 역할인가, 본인이 작성한 요청은 아닌가" 검사를 여기에 넣는다
        // 꺼낸다: 결정하는 사람과 요청
        User decider = userRepository.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("행위자를 찾을 수 없습니다: " + actorId));
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        // 바꾼다
        request.approve();

        // 대장에 적는다
        decisionRepository.save(new ApprovalDecision(
                request, ApprovalStep.APPROVAL, decider, DecisionResult.APPROVED, comment));

        // 넣는다, 답한다
        requestRepository.saveAndFlush(request);
        return ExpenditureResponse.from(request);
    }

    @Transactional
    public ExpenditureResponse reject(Long actorId, Long requestId, String comment) {
        // M5에서 "승인자 역할인가, 본인이 작성한 요청은 아닌가" 검사를 여기에 넣는다
        // 꺼낸다: 결정하는 사람과 요청
        User decider = userRepository.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("행위자를 찾을 수 없습니다: " + actorId));
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        // 바꾼다
        request.reject();

        // 대장에 적는다
        decisionRepository.save(new ApprovalDecision(
                request, ApprovalStep.APPROVAL, decider, DecisionResult.REJECTED, comment));

        // 넣는다, 답한다
        requestRepository.saveAndFlush(request);
        return ExpenditureResponse.from(request);
    }
}