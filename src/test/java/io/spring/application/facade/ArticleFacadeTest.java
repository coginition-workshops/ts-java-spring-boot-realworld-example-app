package io.spring.application.facade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import io.spring.api.exception.NoAuthorizationException;
import io.spring.api.exception.ResourceNotFoundException;
import io.spring.application.ArticleQueryService;
import io.spring.application.article.ArticleCommandService;
import io.spring.application.article.NewArticleParam;
import io.spring.application.article.UpdateArticleParam;
import io.spring.application.data.ArticleData;
import io.spring.application.data.ProfileData;
import io.spring.core.article.Article;
import io.spring.core.article.ArticleRepository;
import io.spring.core.favorite.ArticleFavorite;
import io.spring.core.favorite.ArticleFavoriteRepository;
import io.spring.core.user.User;
import java.util.Arrays;
import java.util.Optional;
import org.joda.time.DateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ArticleFacadeTest {

  @Mock private ArticleCommandService articleCommandService;
  @Mock private ArticleQueryService articleQueryService;
  @Mock private ArticleRepository articleRepository;
  @Mock private ArticleFavoriteRepository articleFavoriteRepository;

  private ArticleFacade articleFacade;
  private User user;
  private Article article;
  private ArticleData articleData;

  @BeforeEach
  void setUp() {
    articleFacade =
        new ArticleFacade(
            articleCommandService,
            articleQueryService,
            articleRepository,
            articleFavoriteRepository);

    user = new User("test@test.com", "testuser", "password", "bio", "image");
    article =
        new Article("Test Title", "Description", "Body", Arrays.asList("java", "spring"), user.getId());
    articleData =
        new ArticleData(
            article.getId(),
            article.getSlug(),
            article.getTitle(),
            article.getDescription(),
            article.getBody(),
            false,
            0,
            new DateTime(),
            new DateTime(),
            Arrays.asList("java", "spring"),
            new ProfileData(user.getId(), user.getUsername(), user.getBio(), user.getImage(), false));
  }

  @Test
  void createArticle_shouldReturnArticleData() {
    NewArticleParam param =
        NewArticleParam.builder()
            .title("Test Title")
            .description("Description")
            .body("Body")
            .tagList(Arrays.asList("java", "spring"))
            .build();

    when(articleCommandService.createArticle(any(), eq(user))).thenReturn(article);
    when(articleQueryService.findById(eq(article.getId()), eq(user)))
        .thenReturn(Optional.of(articleData));

    ArticleData result = articleFacade.createArticle(param, user);

    assertNotNull(result);
    assertEquals(articleData.getTitle(), result.getTitle());
    verify(articleCommandService).createArticle(any(), eq(user));
  }

  @Test
  void getArticleBySlug_shouldReturnArticleData() {
    when(articleQueryService.findBySlug(eq(article.getSlug()), eq(user)))
        .thenReturn(Optional.of(articleData));

    Optional<ArticleData> result = articleFacade.getArticleBySlug(article.getSlug(), user);

    assertTrue(result.isPresent());
    assertEquals(articleData.getTitle(), result.get().getTitle());
  }

  @Test
  void updateArticle_shouldReturnUpdatedArticleData() {
    UpdateArticleParam param = new UpdateArticleParam("New Title", "New Body", "New Description");

    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(articleCommandService.updateArticle(eq(article), any())).thenReturn(article);
    when(articleQueryService.findBySlug(any(), eq(user))).thenReturn(Optional.of(articleData));

    ArticleData result = articleFacade.updateArticle(article.getSlug(), param, user);

    assertNotNull(result);
    verify(articleCommandService).updateArticle(eq(article), any());
  }

  @Test
  void updateArticle_shouldThrowNoAuthorizationException_whenUserNotAuthor() {
    User anotherUser = new User("other@test.com", "other", "password", "", "");
    UpdateArticleParam param = new UpdateArticleParam("New Title", "New Body", "New Description");

    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));

    assertThrows(
        NoAuthorizationException.class,
        () -> articleFacade.updateArticle(article.getSlug(), param, anotherUser));
  }

  @Test
  void updateArticle_shouldThrowResourceNotFoundException_whenArticleNotFound() {
    UpdateArticleParam param = new UpdateArticleParam("New Title", "New Body", "New Description");

    when(articleRepository.findBySlug(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> articleFacade.updateArticle("non-existent", param, user));
  }

  @Test
  void deleteArticle_shouldRemoveArticle() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));

    articleFacade.deleteArticle(article.getSlug(), user);

    verify(articleRepository).remove(eq(article));
  }

  @Test
  void deleteArticle_shouldThrowNoAuthorizationException_whenUserNotAuthor() {
    User anotherUser = new User("other@test.com", "other", "password", "", "");

    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));

    assertThrows(
        NoAuthorizationException.class,
        () -> articleFacade.deleteArticle(article.getSlug(), anotherUser));
  }

  @Test
  void favoriteArticle_shouldSaveFavoriteAndReturnArticleData() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(articleQueryService.findById(eq(article.getId()), eq(user)))
        .thenReturn(Optional.of(articleData));

    ArticleData result = articleFacade.favoriteArticle(article.getSlug(), user);

    assertNotNull(result);
    verify(articleFavoriteRepository).save(any(ArticleFavorite.class));
  }

  @Test
  void unfavoriteArticle_shouldRemoveFavoriteAndReturnArticleData() {
    ArticleFavorite favorite = new ArticleFavorite(article.getId(), user.getId());

    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));
    when(articleFavoriteRepository.find(eq(article.getId()), eq(user.getId())))
        .thenReturn(Optional.of(favorite));
    when(articleQueryService.findById(eq(article.getId()), eq(user)))
        .thenReturn(Optional.of(articleData));

    ArticleData result = articleFacade.unfavoriteArticle(article.getSlug(), user);

    assertNotNull(result);
    verify(articleFavoriteRepository).remove(eq(favorite));
  }

  @Test
  void getArticleEntityBySlug_shouldReturnArticle() {
    when(articleRepository.findBySlug(eq(article.getSlug()))).thenReturn(Optional.of(article));

    Article result = articleFacade.getArticleEntityBySlug(article.getSlug());

    assertNotNull(result);
    assertEquals(article.getSlug(), result.getSlug());
  }

  @Test
  void getArticleEntityBySlug_shouldThrowResourceNotFoundException_whenNotFound() {
    when(articleRepository.findBySlug(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> articleFacade.getArticleEntityBySlug("non-existent"));
  }
}
