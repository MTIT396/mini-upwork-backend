package mtit.project.mini_upwork.service.provider;

import org.springframework.data.domain.Pageable;
import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.repository.model.JpaUser;

import java.util.List;

public interface IUserProvider {
    JpaUser getUserDataByUserName(String username);

    JpaUser getUserDataByUserId(Long userId);

    PageableObject<List<JpaUser>> getAllUser(Pageable pageable);
}
