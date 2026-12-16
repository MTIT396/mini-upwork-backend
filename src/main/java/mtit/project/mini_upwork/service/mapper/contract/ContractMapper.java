package mtit.project.mini_upwork.service.mapper.contract;

import mtit.project.mini_upwork.repository.model.*;
import mtit.project.mini_upwork.controller.dto.contract.ContractResponse;
import mtit.project.mini_upwork.controller.dto.milestone.MilestoneResponse;
import org.mapstruct.Mapper;

import java.util.*;

@Mapper(componentModel = "spring")
public interface ContractMapper {
    ContractResponse toResponse(JpaContract c);

    MilestoneResponse toResponse(JpaMilestone m);

    List<MilestoneResponse> toMilestoneResponses(List<JpaMilestone> m);
}
