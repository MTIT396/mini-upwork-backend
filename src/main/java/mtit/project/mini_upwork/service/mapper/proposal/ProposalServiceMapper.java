package mtit.project.mini_upwork.service.mapper.proposal;

import mtit.project.mini_upwork.repository.model.JpaProposal;
import mtit.project.mini_upwork.service.dto.proposal.ProposalResponseDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProposalServiceMapper {
    ProposalResponseDto toDto(JpaProposal proposal);

    List<ProposalResponseDto> toDtoList(List<JpaProposal> proposals);
}
