package mtit.project.mini_upwork.controller.process.submission;

import lombok.RequiredArgsConstructor;
import mtit.project.mini_upwork.common.web.enumeration.ResponseCode;
import mtit.project.mini_upwork.common.web.response.*;
import mtit.project.mini_upwork.controller.dto.submission.SubmissionFileResponse;
import mtit.project.mini_upwork.controller.mapper.submission.SubmissionFileControllerMapper;
import mtit.project.mini_upwork.helper.AuthHelper;
import mtit.project.mini_upwork.service.SubmissionFileService;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("api/v1/submissions/{id}/files")
@RequiredArgsConstructor
public class SubmissionFileController {
    private final SubmissionFileService service;
    private final SubmissionFileControllerMapper mapper;
    private final AuthHelper authHelper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseAPI<SubmissionFileResponse>> upload(
            @PathVariable Long id, @RequestPart("file") MultipartFile file) {
        var data = mapper.toDomain(service.upload(authHelper.getUser().getId(), id, file));
        return ResponseEntity.status(HttpStatus.CREATED).body(response(data));
    }

    @GetMapping
    public ResponseEntity<ResponseAPI<List<SubmissionFileResponse>>> list(@PathVariable Long id) {
        return ResponseEntity.ok(response(mapper.toDomainList(service.list(authHelper.getUser().getId(), id))));
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<ResponseAPI<ResponseMessage>> delete(@PathVariable Long id, @PathVariable Long fileId) {
        service.delete(authHelper.getUser().getId(), id, fileId);
        return ResponseEntity.ok(response(new ResponseMessage("Submission file deleted")));
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, @PathVariable Long fileId) {
        var file = service.download(authHelper.getUser().getId(), id, fileId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store").body(file.resource());
    }

    private <T> ResponseAPI<T> response(T data) {
        return ResponseAPI.<T>builder().code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage()).status(true).data(data).build();
    }
}
