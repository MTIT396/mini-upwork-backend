package mtit.project.mini_upwork.service.provider;

import mtit.project.mini_upwork.repository.model.JpaUser;
import java.util.Optional;

public interface IEmailProvider {
    Optional<JpaUser> getUserFromOtp(String otp) throws Exception;
    
}
