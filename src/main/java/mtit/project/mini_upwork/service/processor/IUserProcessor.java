package mtit.project.mini_upwork.service.processor;

import mtit.project.mini_upwork.repository.model.JpaUser;
import mtit.project.mini_upwork.service.dto.user.UserDto;

public interface IUserProcessor {
    JpaUser edit(UserDto userData, UserDto ownerDto);
    
}
