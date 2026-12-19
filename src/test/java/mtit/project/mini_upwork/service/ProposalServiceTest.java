package mtit.project.mini_upwork.service;

import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.repository.*;
import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.repository.model.enumeration.*;
import mtit.project.mini_upwork.service.provider.IFreelancerProfileProvider;
import mtit.project.mini_upwork.service.validator.IEligibilityRoleValidator;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProposalServiceTest {
    final JpaProposalRepository proposals = mock(JpaProposalRepository.class);
    final JpaContractRepository contracts = mock(JpaContractRepository.class);
    final JpaJobRepository jobs = mock(JpaJobRepository.class);
    final ProposalService service = new ProposalService(proposals, contracts, jobs,
            mock(IFreelancerProfileProvider.class), mock(IEligibilityRoleValidator.class), org.mapstruct.factory.Mappers.getMapper(mtit.project.mini_upwork.service.mapper.proposal.ProposalServiceMapper.class));
    JpaJob job;
    JpaProposal proposal;

    @BeforeEach
    void setup() {
        job = JpaJob.builder().id(1L).clientUserId(10L).title("Build API").status(JobStatus.OPEN).build();
        proposal = JpaProposal.builder().id(2L).jobId(1L).freelancerUserId(20L)
                .proposedAmount(new BigDecimal("1500.00")).currencyCode("USD")
                .proposedDurationDays(30).build();
        when(proposals.findJobIdById(2L)).thenReturn(Optional.of(1L));
        when(proposals.findById(2L)).thenReturn(Optional.of(proposal));
        when(jobs.findByIdForUpdate(1L)).thenReturn(Optional.of(job));
        when(proposals.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void acceptsAndCreatesContractAndRejectsOtherPendingProposals() {
        var other = JpaProposal.builder().id(3L).jobId(1L).freelancerUserId(30L).build();
        when(proposals.findByJobIdAndStatus(1L, ProposalStatus.SUBMITTED))
                .thenReturn(List.of(proposal, other));
        assertEquals("ACCEPTED", service.decide(10L, 2L, true).getStatus());
        assertEquals(ProposalStatus.REJECTED, other.getStatus());
        assertEquals(JobStatus.IN_PROGRESS, job.getStatus());
        verify(contracts).save(argThat(c -> c.getJobId().equals(1L)
                && c.getProposalId().equals(2L) && c.getTotalAmount().equals(proposal.getProposedAmount())
                && c.getFreelancerUserId().equals(20L) && c.getTitle().equals("Build API") && c.getStatus().equals("PENDING")
                && c.getStartAt() == null && c.getEndAt() == null && c.getTerms() == null));
    }

    @Test
    void rejectsDecisionByNonOwner() {
        assertThrows(RoleInsufficientException.class, () -> service.decide(20L, 2L, true));
        verifyNoInteractions(contracts);
    }

    @Test
    void cannotWithdrawAcceptedProposal() {
        proposal.setStatus(ProposalStatus.ACCEPTED);
        assertThrows(ValidationFailedException.class, () -> service.withdraw(20L, 2L));
        verify(proposals, never()).saveAndFlush(any());
    }

    @Test
    void cannotAcceptWhenJobNotOpen() {
        job.setStatus(JobStatus.CLOSED);
        assertThrows(ValidationFailedException.class, () -> service.decide(10L, 2L, true));
        verifyNoInteractions(contracts);
    }

    @Test
    void cannotCreateSecondContract() {
        when(contracts.existsByJobId(1L)).thenReturn(true);
        assertThrows(DuplicateDataException.class, () -> service.decide(10L, 2L, true));
        verify(contracts, never()).save(any());
    }
}
