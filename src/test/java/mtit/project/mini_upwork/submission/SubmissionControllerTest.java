package mtit.project.mini_upwork.submission;

import mtit.project.mini_upwork.common.web.response.PageableObject;
import mtit.project.mini_upwork.controller.mapper.submission.*;
import mtit.project.mini_upwork.controller.process.submission.*;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.repository.model.enumeration.SubmissionStatus;
import mtit.project.mini_upwork.service.*;
import mtit.project.mini_upwork.service.dto.submission.*;
import mtit.project.mini_upwork.service.dto.user.UserDto;
import org.junit.jupiter.api.*;
import org.mapstruct.factory.Mappers;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SubmissionControllerTest {
    private final SubmissionService service = mock(SubmissionService.class);
    private final SubmissionFileService fileService = mock(SubmissionFileService.class);
    private final AuthHelper auth = mock(AuthHelper.class);
    private MockMvc mvc;

    @BeforeEach void setup() {
        var user = new UserDto();
        user.setId(2L);
        when(auth.getUser()).thenReturn(user);
        mvc = MockMvcBuilders.standaloneSetup(
                new SubmissionController(service, Mappers.getMapper(SubmissionControllerMapper.class), auth),
                new SubmissionFileController(fileService, Mappers.getMapper(SubmissionFileControllerMapper.class), auth))
                .setCustomArgumentResolvers(new org.springframework.data.web.PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test void createMapsRequestAndReturnsTypedResponse() throws Exception {
        when(service.create(eq(2L), eq(20L), any())).thenReturn(SubmissionResponseDto.builder()
                .id(30L).milestoneId(20L).version(1).status(SubmissionStatus.PENDING).build());
        mvc.perform(post("/api/v1/milestones/20/submissions").contentType("application/json")
                        .content(new tools.jackson.databind.ObjectMapper().writeValueAsString(java.util.Map.of("note", "Delivery notes"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(30))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
        verify(service).create(eq(2L), eq(20L), argThat(dto -> dto.getNote().equals("Delivery notes")));
    }

    @Test void historyPreservesPaginationEnvelope() throws Exception {
        when(service.history(eq(2L), eq(20L), any())).thenReturn(PageableObject.<List<SubmissionResponseDto>>builder()
                .content(List.of(SubmissionResponseDto.builder().id(30L).version(2).build()))
                .currentPage(0).totalPage(1).totalElements(1L).build());
        mvc.perform(get("/api/v1/milestones/20/submissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].version").value(2))
                .andExpect(jsonPath("$.data.total_elements").value(1));
    }

    @Test void revisionRequiresFeedbackAndMapsValidRequest() throws Exception {
        mvc.perform(patch("/api/v1/submissions/30/request-revision").contentType("application/json")
                        .content(new tools.jackson.databind.ObjectMapper().writeValueAsString(java.util.Map.of("reviewFeedback", "   "))))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
        when(service.requestRevision(eq(2L), eq(30L), any())).thenReturn(SubmissionResponseDto.builder()
                .id(30L).status(SubmissionStatus.REVISION_REQUESTED).build());
        mvc.perform(patch("/api/v1/submissions/30/request-revision").contentType("application/json")
                        .content(new tools.jackson.databind.ObjectMapper().writeValueAsString(java.util.Map.of("reviewFeedback", "Fix tests"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REVISION_REQUESTED"));
    }

    @Test void uploadAcceptsMultipartAndReturnsFileMetadata() throws Exception {
        when(fileService.upload(eq(2L), eq(30L), any())).thenReturn(SubmissionFileResponseDto.builder()
                .id(5L).submissionId(30L).fileName("work.zip").fileSize(3L).build());
        mvc.perform(multipart("/api/v1/submissions/30/files")
                        .file(new MockMultipartFile("file", "work.zip", "application/zip", new byte[]{1,2,3})))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.fileName").value("work.zip"))
                .andExpect(jsonPath("$.data.fileSize").value(3));
    }

    @Test void downloadIsAnAttachmentAndNeverInlineContent() throws Exception {
        when(fileService.download(2L, 30L, 5L)).thenReturn(
                new SubmissionFileDownloadDto("work.txt", new ByteArrayResource(new byte[]{1,2,3})));
        mvc.perform(get("/api/v1/submissions/30/files/5/download"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/octet-stream"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Cache-Control", "private, no-store"))
                .andExpect(content().bytes(new byte[]{1,2,3}));
    }
}
