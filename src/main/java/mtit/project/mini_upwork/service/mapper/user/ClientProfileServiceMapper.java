package mtit.project.mini_upwork.service.mapper.user;

import mtit.project.mini_upwork.repository.model.JpaClientProfile;
import mtit.project.mini_upwork.service.dto.user.ClientProfileDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientProfileServiceMapper {

    // entity -> service.dto (output)
    ClientProfileDto toDto(JpaClientProfile entity);

    List<ClientProfileDto> toDtoList(List<JpaClientProfile> entities);

    // service.dto (input) -> entity (create)
    // id, timestamps do JPA tự sinh
    @Mapping(target = "id", ignore = true)
    JpaClientProfile toEntity(ClientProfileDto dto);

    // cập nhật entity có sẵn từ service.dto (update)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    void updateEntity(@MappingTarget JpaClientProfile entity, ClientProfileDto dto);
}