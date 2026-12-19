package mtit.project.mini_upwork.submission;

import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.service.provider.internal.submission.LocalSubmissionFileStorageProvider;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class SubmissionFileStorageTest {
    @TempDir Path directory;

    @Test void storesExactBytesAndDeletes() throws Exception {
        var storage = new LocalSubmissionFileStorageProvider(directory.toString(), 100);
        var upload = new MockMultipartFile("file", "delivery.zip", "application/zip", new byte[]{1,2,3});
        assertEquals(3, storage.store(5L, upload));
        assertArrayEquals(new byte[]{1,2,3}, storage.load(5L).getContentAsByteArray());
        storage.delete(5L);
        assertThrows(ResourceNotFound.class, () -> storage.load(5L));
    }

    @Test void rejectsEmptyAndOversizeUploadsWithoutLeavingFiles() {
        var storage = new LocalSubmissionFileStorageProvider(directory.toString(), 2);
        assertThrows(ValidationFailedException.class, () -> storage.store(1L, new MockMultipartFile("file", new byte[0])));
        assertThrows(ValidationFailedException.class, () -> storage.store(2L, new MockMultipartFile("file", new byte[3])));
        assertFalse(Files.exists(directory.resolve("1.bin")));
        assertFalse(Files.exists(directory.resolve("2.bin")));
    }

    @Test void refusesToOverwriteExistingFile() throws Exception {
        var storage = new LocalSubmissionFileStorageProvider(directory.toString(), 100);
        storage.store(1L, new MockMultipartFile("file", new byte[]{1}));
        assertThrows(java.io.UncheckedIOException.class, () -> storage.store(1L, new MockMultipartFile("file", new byte[]{2})));
        assertArrayEquals(new byte[]{1}, storage.load(1L).getContentAsByteArray());
    }
}
