package mtit.project.mini_upwork.service.provider.internal.job;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.repository.JpaJobCategoryRepository;
import mtit.project.mini_upwork.repository.model.JpaJobCategory;
import mtit.project.mini_upwork.service.provider.IJobCategoryProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DefaultJobCategoryProvider implements IJobCategoryProvider {

    private final JpaJobCategoryRepository jpaJobCategoryRepository;

    @Override
    public Optional<JpaJobCategory> findById(Long id) {
        return jpaJobCategoryRepository.findById(id);
    }

    @Override
    public JpaJobCategory getByIdOrThrow(Long id) {
        return jpaJobCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Job category not found: " + id));
    }

    @Override
    public Optional<JpaJobCategory> findByName(String name) {
        return jpaJobCategoryRepository.findByName(name);
    }

    @Override
    public boolean existsByName(String name) {
        return jpaJobCategoryRepository.existsByName(name);
    }

    @Override
    public List<JpaJobCategory> findAllActive() {
        return jpaJobCategoryRepository.findAllByIsActiveTrueOrderByNameAsc();
    }

    @Override
    public List<JpaJobCategory> findAll() {
        return jpaJobCategoryRepository.findAll();
    }

    @Override
    public JpaJobCategory save(JpaJobCategory entity) {
        return jpaJobCategoryRepository.save(entity);
    }
}