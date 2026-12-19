package mtit.project.mini_upwork.submission;

import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.repository.model.enumeration.*;
import mtit.project.mini_upwork.service.dto.submission.*;
import mtit.project.mini_upwork.service.processor.internal.submission.DefaultSubmissionProcessor;
import mtit.project.mini_upwork.service.provider.ISubmissionProvider;
import org.junit.jupiter.api.*;
import org.springframework.data.domain.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmissionProcessorTest {
    private final ISubmissionProvider provider = mock(ISubmissionProvider.class);
    private final DefaultSubmissionProcessor processor = new DefaultSubmissionProcessor(provider);
    private JpaContract contract;
    private JpaMilestone milestone;
    private JpaSubmission submission;

    @BeforeEach
    void setup() {
        contract = JpaContract.builder().id(10L).clientUserId(1L).freelancerUserId(2L).status("ACTIVE").build();
        milestone = JpaMilestone.builder().id(20L).contractId(10L).build();
        submission = JpaSubmission.builder().id(30L).milestoneId(20L).contractId(10L)
                .submittedByUserId(2L).version(1).note("Delivery v1").build();
        when(provider.getMilestoneContractId(20L)).thenReturn(10L);
        when(provider.getSubmissionContractId(30L)).thenReturn(10L);
        when(provider.lockContract(10L)).thenReturn(contract);
        when(provider.getContract(10L)).thenReturn(contract);
        when(provider.getMilestone(20L)).thenReturn(milestone);
        when(provider.getByIdOrThrow(30L)).thenReturn(submission);
        when(provider.latest(20L)).thenReturn(Optional.empty());
        when(provider.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test void createsFirstVersionAndStartsMilestone() {
        var result = processor.create(2L, 20L, new SubmissionDto("Work delivered"));
        assertEquals(1, result.getVersion());
        assertEquals(10L, result.getContractId());
        assertEquals(2L, result.getSubmittedByUserId());
        assertEquals(SubmissionStatus.PENDING, result.getStatus());
        assertEquals(MilestoneStatus.IN_PROGRESS, milestone.getStatus());
        assertNotNull(milestone.getSubmittedAt());
        var order = inOrder(provider);
        order.verify(provider).getMilestoneContractId(20L);
        order.verify(provider).lockContract(10L);
        order.verify(provider).getMilestone(20L);
    }

    @Test void createsNewVersionWithoutChangingPreviousSubmission() {
        submission.setStatus(SubmissionStatus.REVISION_REQUESTED);
        when(provider.latest(20L)).thenReturn(Optional.of(submission));
        var next = processor.create(2L, 20L, new SubmissionDto("Fixed version"));
        assertEquals(2, next.getVersion());
        assertNull(next.getId());
        assertEquals(SubmissionStatus.REVISION_REQUESTED, submission.getStatus());
        assertEquals("Delivery v1", submission.getNote());
        verify(provider, never()).save(submission);
    }

    @Test void preventsAnotherPendingOrApprovedSubmission() {
        when(provider.latest(20L)).thenReturn(Optional.of(submission));
        assertThrows(ValidationFailedException.class, () -> processor.create(2L, 20L, new SubmissionDto()));
        submission.setStatus(SubmissionStatus.APPROVED);
        assertThrows(ValidationFailedException.class, () -> processor.create(2L, 20L, new SubmissionDto()));
        verify(provider, never()).save(any());
    }

    @Test void rejectsWrongFreelancerAndInactiveContract() {
        assertThrows(RoleInsufficientException.class, () -> processor.create(1L, 20L, new SubmissionDto()));
        contract.setStatus("PENDING");
        assertThrows(ValidationFailedException.class, () -> processor.create(2L, 20L, new SubmissionDto()));
    }

    @Test void rejectsCompletedAndCancelledMilestones() {
        for (var status : new MilestoneStatus[]{MilestoneStatus.COMPLETED, MilestoneStatus.CANCELLED}) {
            milestone.setStatus(status);
            assertThrows(ValidationFailedException.class, () -> processor.create(2L, 20L, new SubmissionDto()));
        }
    }

    @Test void approvalCompletesMilestoneAndRecordsReviewer() {
        milestone.setStatus(MilestoneStatus.IN_PROGRESS);
        when(provider.latest(20L)).thenReturn(Optional.of(submission));
        var result = processor.approve(1L, 30L);
        assertEquals(SubmissionStatus.APPROVED, result.getStatus());
        assertEquals(1L, result.getReviewerUserId());
        assertNotNull(result.getReviewedAt());
        assertEquals(MilestoneStatus.COMPLETED, milestone.getStatus());
        assertEquals(result.getReviewedAt(), milestone.getCompletedAt());
        assertThrows(ValidationFailedException.class, () -> processor.approve(1L, 30L));
    }

    @Test void revisionKeepsMilestoneOpenAndFreezesOldFiles() {
        milestone.setStatus(MilestoneStatus.IN_PROGRESS);
        when(provider.latest(20L)).thenReturn(Optional.of(submission));
        var result = processor.requestRevision(1L, 30L, new SubmissionReviewDto("Please fix tests"));
        assertEquals(SubmissionStatus.REVISION_REQUESTED, result.getStatus());
        assertEquals("Please fix tests", result.getReviewFeedback());
        assertEquals(MilestoneStatus.IN_PROGRESS, milestone.getStatus());
        assertNull(milestone.getCompletedAt());
        assertThrows(ValidationFailedException.class, () -> processor.requireEditable(2L, 30L));
    }

    @Test void rejectsFreelancerReviewAndBlankFeedback() {
        assertThrows(RoleInsufficientException.class, () -> processor.approve(2L, 30L));
        assertThrows(ValidationFailedException.class, () -> processor.requestRevision(1L, 30L, new SubmissionReviewDto("  ")));
    }

    @Test void rejectsReviewAndFileChangesToOlderVersion() {
        milestone.setStatus(MilestoneStatus.IN_PROGRESS);
        when(provider.latest(20L)).thenReturn(Optional.of(JpaSubmission.builder().id(31L).version(2).build()));
        assertThrows(ValidationFailedException.class, () -> processor.approve(1L, 30L));
        assertThrows(ValidationFailedException.class, () -> processor.requireEditable(2L, 30L));
    }

    @Test void onlyPartiesCanReadHistoryOrDetails() {
        assertSame(submission, processor.getById(1L, 30L));
        assertSame(submission, processor.getById(2L, 30L));
        assertThrows(RoleInsufficientException.class, () -> processor.getById(99L, 30L));
        assertThrows(RoleInsufficientException.class, () -> processor.history(99L, 20L, PageRequest.of(0, 10)));
    }
}
