package mtit.project.mini_upwork.controller.mapper.proposal;

import mtit.project.mini_upwork.controller.dto.proposal.ProposalResponse;
import mtit.project.mini_upwork.service.dto.proposal.ProposalResponseDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProposalControllerMapper {
    ProposalResponse toDomain(ProposalResponseDto dto);

    List<ProposalResponse> toDomainList(List<ProposalResponseDto> dtos);
}
