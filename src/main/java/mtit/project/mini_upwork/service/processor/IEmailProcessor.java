package mtit.project.mini_upwork.service.processor;

import jakarta.mail.MessagingException;
import mtit.project.mini_upwork.service.dto.user.UserDto;

public interface IEmailProcessor {
    void sendOtp(UserDto userData) throws MessagingException;
}
