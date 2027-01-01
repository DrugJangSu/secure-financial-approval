package io.github.drugjangsu.sfas.expenditure;

import java.util.List;
import io.github.drugjangsu.sfas.approval.ApprovalDecisionRepository;
import io.github.drugjangsu.sfas.approval.DecisionResponse;
import io.github.drugjangsu.sfas.user.User;
import io.github.drugjangsu.sfas.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenditureRequestService {

    private final ExpenditureRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ApprovalDecisionRepository decisionRepository;

    public ExpenditureRequestService(ExpenditureRequestRepository requestRepository,
                                     UserRepository userRepository,
                                     ApprovalDecisionRepository decisionRepository) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.decisionRepository = decisionRepository;
    }

    @Transactional
    public ExpenditureResponse create(Long actorId, ExpenditureCreateRequest body) {
        User requester = userRepository.findById(actorId)
                .orElseThrow(() -> new IllegalArgumentException("행위자를 찾을 수 없습니다: " + actorId));

        ExpenditureRequest request = new ExpenditureRequest(
                requester, body.title(), body.category(), body.amount(), body.reason());

        ExpenditureRequest saved = requestRepository.save(request);

        return ExpenditureResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ExpenditureDetailResponse get(Long actorId, Long requestId) {
        // 꺼낸다: 요청
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        // 꺼낸다: 그 요청의 결재 기록을 답장 양식으로 옮긴다
        List<DecisionResponse> decisions = decisionRepository.findByRequestIdOrderByIdAsc(requestId)
                .stream()
                .map(DecisionResponse::from)
                .toList();

        // 답한다
        return ExpenditureDetailResponse.of(request, decisions);
    }

    @Transactional(readOnly = true)
    public List<ExpenditureResponse> listMine(Long actorId) {
        return requestRepository.findByRequesterIdOrderByIdDesc(actorId)
                .stream()
                .map(ExpenditureResponse::from)
                .toList();
    }

    @Transactional
    public ExpenditureResponse update(Long actorId, Long requestId, ExpenditureUpdateRequest body) {
        // M5에서 "행위자가 이 요청의 작성자인가" 검사를 여기에 넣는다
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        request.update(body.title(), body.category(), body.amount(), body.reason());
        requestRepository.saveAndFlush(request);

        return ExpenditureResponse.from(request);
    }

    @Transactional
    public ExpenditureResponse submit(Long actorId, Long requestId) {
        // M5에서 "행위자가 이 요청의 작성자인가" 검사를 여기에 넣는다
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        request.submit();
        requestRepository.saveAndFlush(request);

        return ExpenditureResponse.from(request);
    }

    @Transactional
    public ExpenditureResponse cancel(Long actorId, Long requestId) {
        // M5에서 "행위자가 이 요청의 작성자인가" 검사를 여기에 넣는다
        ExpenditureRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId));

        request.cancel();
        requestRepository.saveAndFlush(request);

        return ExpenditureResponse.from(request);
    }

}
