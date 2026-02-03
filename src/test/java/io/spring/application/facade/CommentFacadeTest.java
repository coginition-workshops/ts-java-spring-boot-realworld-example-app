package io.spring.application.facade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import io.spring.api.exception.NoAuthorizationException;
import io.spring.api.exception.ResourceNotFoundException;
import io.spring.application.CommentQueryService;
import io.spring.application.data.CommentData;
import io.spring.application.data.ProfileData;
import io.spring.core.article.Article;
import io.spring.core.article.ArticleRepository;
import io.spring.core.comment.Comment;
import io.spring.core.comment.CommentRepository;
import io.spring.core.user.User;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CommentFacadeTest {

  @Mock private ArticleRepository articleRepository;
  @Mock private CommentRepository commentRepository;
  @Mock private CommentQueryService commentQueryService;

  private CommentFacade commentFacade;
  private User user;
  private Article article;
  private Comment comment;
  private CommentData commentData;

  @BeforeEach
  void setUp() {
    commentFacade = new CommentFacade(articleRepository, commentRepository, commentQueryService);

    user = new User("test@test.com", "testuser", "password", "bio", "image");
    article =
        new Article("Test Title", "Description", "Body", Arrays.asList("java", "spring"), user.getId());
    comment = new Comment("Test comment body", user.getId(), article.getId());
    commentData =
        new CommentData(
            comment.getId(),
            comment.getBody(),
            comment.getArticleId(),
            comment.getCreatedAt(),
            comment.getCreatedAt(),
            new ProfileData(user.getId(), user.getUsername(), user.getBio(), user.getImage(), false));
  }

  @Test
  void createComment_shouldReturnCommentData() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(commentQueryService.findById(any(), eq(user))).thenReturn(Optional.of(commentData));

    CommentData result = commentFacade.createComment(article.getSlug(), "Test comment body", user);

    assertNotNull(result);
    assertEquals(commentData.getBody(), result.getBody());
    verify(commentRepository).save(any(Comment.class));
  }

  @Test
  void createComment_shouldThrowResourceNotFoundException_whenArticleNotFound() {
    when(articleRepository.findBySlug(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> commentFacade.createComment("non-existent", "Test comment", user));
  }

  @Test
  void getCommentsByArticleSlug_shouldReturnCommentList() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(commentQueryService.findByArticleId(eq(article.getId()), eq(user)))
        .thenReturn(Arrays.asList(commentData));

    List<CommentData> result = commentFacade.getCommentsByArticleSlug(article.getSlug(), user);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(commentData.getBody(), result.get(0).getBody());
  }

  @Test
  void getCommentsByArticleSlug_shouldThrowResourceNotFoundException_whenArticleNotFound() {
    when(articleRepository.findBySlug(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> commentFacade.getCommentsByArticleSlug("non-existent", user));
  }

  @Test
  void deleteComment_shouldRemoveComment() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(commentRepository.findById(eq(article.getId()), eq(comment.getId())))
        .thenReturn(Optional.of(comment));

    commentFacade.deleteComment(article.getSlug(), comment.getId(), user);

    verify(commentRepository).remove(eq(comment));
  }

  @Test
  void deleteComment_shouldThrowNoAuthorizationException_whenUserNotAuthor() {
    User anotherUser = new User("other@test.com", "other", "password", "", "");

    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(commentRepository.findById(eq(article.getId()), eq(comment.getId())))
        .thenReturn(Optional.of(comment));

    assertThrows(
        NoAuthorizationException.class,
        () -> commentFacade.deleteComment(article.getSlug(), comment.getId(), anotherUser));
  }

  @Test
  void deleteComment_shouldThrowResourceNotFoundException_whenArticleNotFound() {
    when(articleRepository.findBySlug(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> commentFacade.deleteComment("non-existent", comment.getId(), user));
  }

  @Test
  void deleteComment_shouldThrowResourceNotFoundException_whenCommentNotFound() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(commentRepository.findById(any(), any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> commentFacade.deleteComment(article.getSlug(), "non-existent", user));
  }
}
