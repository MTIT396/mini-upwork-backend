package mtit.project.mini_upwork.service.processor.internal.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mtit.project.mini_upwork.exception.DuplicateDataException;
import mtit.project.mini_upwork.repository.model.JpaFreelancerProfile;
import mtit.project.mini_upwork.service.dto.user.FreelancerProfileDto;
import mtit.project.mini_upwork.service.mapper.user.FreelancerProfileServiceMapper;
import mtit.project.mini_upwork.service.provider.IFreelancerProfileProvider;
import org.springframework.stereotype.Component;

@Slf4j(topic = "FREELANCER-PROFILE-PROCESSOR")
@Component
@RequiredArgsConstructor
public class FreelancerProfileProcessor {

    private final IFreelancerProfileProvider freelancerProfileProvider;
    private final FreelancerProfileServiceMapper freelancerProfileServiceMapper;

    public JpaFreelancerProfile createProfile(FreelancerProfileDto dto) {
        if (freelancerProfileProvider.existsByUserId(dto.getUserId())) {
            throw new DuplicateDataException(
                    "Freelancer profile already exists for user: " + dto.getUserId());
        }
        log.info("Creating freelancer profile for user {}", dto.getUserId());
        var entity = freelancerProfileServiceMapper.toEntity(dto);
        return freelancerProfileProvider.save(entity);
    }

    public JpaFreelancerProfile getByUserId(Long userId) {
        return freelancerProfileProvider.getByUserIdOrThrow(userId);
    }

    public JpaFreelancerProfile updateProfile(FreelancerProfileDto dto) {
        var existing = freelancerProfileProvider.getByUserIdOrThrow(dto.getUserId());
        log.info("Updating freelancer profile for user {}", dto.getUserId());
        freelancerProfileServiceMapper.updateEntity(existing, dto);
        return freelancerProfileProvider.save(existing);
    }

    public void deleteByUserId(Long userId) {
        var existing = freelancerProfileProvider.getByUserIdOrThrow(userId);
        log.info("Deleting freelancer profile for user {}", userId);
        freelancerProfileProvider.deleteByUserId(existing.getUserId());
    }
}