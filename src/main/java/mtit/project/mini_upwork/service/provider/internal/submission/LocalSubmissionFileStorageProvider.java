package mtit.project.mini_upwork.service.provider.internal.submission;

import mtit.project.mini_upwork.exception.ResourceNotFound;
import mtit.project.mini_upwork.exception.ValidationFailedException;
import mtit.project.mini_upwork.service.provider.ISubmissionFileStorageProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;

@Component
public class LocalSubmissionFileStorageProvider implements ISubmissionFileStorageProvider {
    private final Path root;
    private final long maxBytes;

    // ponytail: single-instance storage; replace this provider with object storage for multiple replicas.
    public LocalSubmissionFileStorageProvider(
            @Value("${app.submission-files.directory:./var/submission-files}") String directory,
            @Value("${app.submission-files.max-bytes:10485760}") long maxBytes) {
        root = Path.of(directory).toAbsolutePath().normalize();
        if (maxBytes <= 0) throw new IllegalArgumentException("max-bytes must be positive");
        this.maxBytes = maxBytes;
    }

    @Override
    public long store(Long fileId, MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() > maxBytes) {
            throw new ValidationFailedException("File must be non-empty and within upload limit");
        }
        var path = path(fileId);
        boolean created = false;
        try {
            Files.createDirectories(root);
            long total = 0;
            try (var input = file.getInputStream();
                 var output = Files.newOutputStream(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                created = true;
                var buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > maxBytes) throw new ValidationFailedException("File exceeds upload limit");
                    output.write(buffer, 0, count);
                }
            }
            if (total == 0) throw new ValidationFailedException("File must be non-empty");
            return total;
        } catch (IOException | RuntimeException e) {
            if (created) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException cleanup) {
                    e.addSuppressed(cleanup);
                }
            }
            if (e instanceof RuntimeException runtime) throw runtime;
            throw new UncheckedIOException("Could not store submission file", (IOException) e);
        }
    }

    @Override
    public Resource load(Long fileId) {
        var path = path(fileId);
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
            throw new ResourceNotFound("Submission file is missing");
        return new FileSystemResource(path);
    }

    @Override
    public void delete(Long fileId) {
        try {
            Files.deleteIfExists(path(fileId));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete submission file", e);
        }
    }

    private Path path(Long fileId) {
        if (fileId == null || fileId <= 0) throw new IllegalArgumentException("Invalid file id");
        return root.resolve(fileId + ".bin");
    }
}
