package com.workflowhub.backend.task.service;

import com.workflowhub.backend.common.response.PagedResponse;
import com.workflowhub.backend.task.dto.CommentRequest;
import com.workflowhub.backend.task.dto.CommentResponse;

public interface CommentService {

    PagedResponse<CommentResponse> getComments(
            Long projectId,
            Long taskId,
            int page,
            int size
    );

    CommentResponse addComment(
            Long projectId,
            Long taskId,
            CommentRequest request
    );

    /** Only the author can edit a comment. */
    CommentResponse updateComment(
            Long projectId,
            Long taskId,
            Long commentId,
            CommentRequest request
    );

    /** The author, a manager or an organization admin can delete. */
    void deleteComment(
            Long projectId,
            Long taskId,
            Long commentId
    );
}
