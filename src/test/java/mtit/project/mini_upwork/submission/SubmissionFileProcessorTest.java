package mtit.project.mini_upwork.submission;

import mtit.project.mini_upwork.exception.*;
import mtit.project.mini_upwork.repository.model.JpaSubmissionFile;
import mtit.project.mini_upwork.service.processor.ISubmissionProcessor;
import mtit.project.mini_upwork.service.processor.internal.submission.DefaultSubmissionFileProcessor;
import mtit.project.mini_upwork.service.provider.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmissionFileProcessorTest {
    final ISubmissionProcessor submissions = mock(ISubmissionProcessor.class);
    final ISubmissionFileProvider files = mock(ISubmissionFileProvider.class);
    final ISubmissionFileStorageProvider storage = mock(ISubmissionFileStorageProvider.class);
    final DefaultSubmissionFileProcessor processor = new DefaultSubmissionFileProcessor(submissions, files, storage);

    @BeforeEach void setup() {
        TransactionSynchronizationManager.initSynchronization();
        when(files.save(any())).thenAnswer(i -> {
            JpaSubmissionFile file = i.getArgument(0);
            file.setId(5L);
            return file;
        });
    }
    @AfterEach void cleanup() { TransactionSynchronizationManager.clearSynchronization(); }

    @Test void uploadStoresPrivateUrlAndCleansUpOnRollback() {
        var upload = new MockMultipartFile("file", "delivery.zip", "application/zip", new byte[]{1,2,3});
        when(storage.store(5L, upload)).thenReturn(3L);
        var file = processor.upload(2L, 30L, upload);
        assertEquals("/api/v1/submissions/30/files/5/download", file.getFileUrl());
        assertEquals(3L, file.getFileSize());
        verify(storage, times(1)).store(5L, upload);
        verify(storage, never()).delete(any());
        TransactionSynchronizationManager.getSynchronizations().forEach(
                s -> s.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        verify(storage).delete(5L);
    }

    @Test void committedUploadPreservesBytes() {
        var upload = new MockMultipartFile("file", "work.txt", "text/plain", new byte[]{1});
        when(storage.store(5L, upload)).thenReturn(1L);
        processor.upload(2L, 30L, upload);
        TransactionSynchronizationManager.getSynchronizations().forEach(
                s -> s.afterCompletion(TransactionSynchronization.STATUS_COMMITTED));
        verify(storage, never()).delete(any());
    }

    @Test void deleteWaitsForCommitAndChecksSubmissionFileAssociation() {
        var file = JpaSubmissionFile.builder().id(5L).submissionId(30L).build();
        when(files.getByIdAndSubmissionIdOrThrow(5L, 30L)).thenReturn(file);
        processor.delete(2L, 30L, 5L);
        verify(files).delete(file);
        verify(storage, never()).delete(any());
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(storage).delete(5L);
    }

    @Test void blocksReviewedSubmissionBeforeTouchingStorage() {
        doThrow(new ValidationFailedException("Already reviewed")).when(submissions).requireEditable(2L, 30L);
        assertThrows(ValidationFailedException.class, () -> processor.delete(2L, 30L, 5L));
        verifyNoInteractions(files, storage);
    }

    @Test void validatesPathAndRequiresParticipantBeforeDownload() {
        var bad = new MockMultipartFile("file", "../secret", "text/plain", new byte[]{1});
        assertThrows(ValidationFailedException.class, () -> processor.upload(2L, 30L, bad));
        doThrow(new RoleInsufficientException("Not a party")).when(submissions).getById(99L, 30L);
        assertThrows(RoleInsufficientException.class, () -> processor.download(99L, 30L, 5L));
        verifyNoInteractions(files, storage);
    }
}
