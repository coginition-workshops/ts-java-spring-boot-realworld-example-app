package io.spring.application.facade;

import io.spring.api.exception.NoAuthorizationException;
import io.spring.api.exception.ResourceNotFoundException;
import io.spring.application.CommentQueryService;
import io.spring.application.data.CommentData;
import io.spring.core.article.Article;
import io.spring.core.article.ArticleRepository;
import io.spring.core.comment.Comment;
import io.spring.core.comment.CommentRepository;
import io.spring.core.service.AuthorizationService;
import io.spring.core.user.User;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Facade service that consolidates comment-related business logic for both REST and GraphQL APIs.
 * This follows the Facade pattern to provide a unified interface for comment operations,
 * eliminating code duplication between the two API layers.
 */
@Service
@AllArgsConstructor
public class CommentFacade {

  private final ArticleRepository articleRepository;
  private final CommentRepository commentRepository;
  private final CommentQueryService commentQueryService;

  /**
   * Creates a new comment on an article.
   *
   * @param slug the article slug
   * @param body the comment body
   * @param user the authenticated user creating the comment
   * @return the created comment data
   * @throws ResourceNotFoundException if the article is not found
   */
  public CommentData createComment(String slug, String body, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    Comment comment = new Comment(body, user.getId(), article.getId());
    commentRepository.save(comment);

    return commentQueryService
        .findById(comment.getId(), user)
        .orElseThrow(ResourceNotFoundException::new);
  }

  /**
   * Retrieves all comments for an article.
   *
   * @param slug the article slug
   * @param user the current user (can be null for anonymous access)
   * @return list of comment data
   * @throws ResourceNotFoundException if the article is not found
   */
  public List<CommentData> getCommentsByArticleSlug(String slug, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    return commentQueryService.findByArticleId(article.getId(), user);
  }

  /**
   * Deletes a comment from an article.
   *
   * @param slug the article slug
   * @param commentId the comment ID
   * @param user the authenticated user
   * @throws ResourceNotFoundException if the article or comment is not found
   * @throws NoAuthorizationException if the user is not authorized to delete the comment
   */
  public void deleteComment(String slug, String commentId, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    Comment comment =
        commentRepository
            .findById(article.getId(), commentId)
            .orElseThrow(ResourceNotFoundException::new);

    if (!AuthorizationService.canWriteComment(user, article, comment)) {
      throw new NoAuthorizationException();
    }

    commentRepository.remove(comment);
  }
}
