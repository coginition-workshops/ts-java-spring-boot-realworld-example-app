package io.spring.application.facade;

import io.spring.api.exception.NoAuthorizationException;
import io.spring.api.exception.ResourceNotFoundException;
import io.spring.application.ArticleQueryService;
import io.spring.application.article.ArticleCommandService;
import io.spring.application.article.NewArticleParam;
import io.spring.application.article.UpdateArticleParam;
import io.spring.application.data.ArticleData;
import io.spring.core.article.Article;
import io.spring.core.article.ArticleRepository;
import io.spring.core.favorite.ArticleFavorite;
import io.spring.core.favorite.ArticleFavoriteRepository;
import io.spring.core.service.AuthorizationService;
import io.spring.core.user.User;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Facade service that consolidates article-related business logic for both REST and GraphQL APIs.
 * This follows the Facade pattern to provide a unified interface for article operations,
 * eliminating code duplication between the two API layers.
 */
@Service
@AllArgsConstructor
public class ArticleFacade {

  private final ArticleCommandService articleCommandService;
  private final ArticleQueryService articleQueryService;
  private final ArticleRepository articleRepository;
  private final ArticleFavoriteRepository articleFavoriteRepository;

  /**
   * Creates a new article.
   *
   * @param newArticleParam the article creation parameters
   * @param user the authenticated user creating the article
   * @return the created article data
   */
  public ArticleData createArticle(NewArticleParam newArticleParam, User user) {
    Article article = articleCommandService.createArticle(newArticleParam, user);
    return articleQueryService
        .findById(article.getId(), user)
        .orElseThrow(ResourceNotFoundException::new);
  }

  /**
   * Retrieves an article by its slug.
   *
   * @param slug the article slug
   * @param user the current user (can be null for anonymous access)
   * @return the article data if found
   */
  public Optional<ArticleData> getArticleBySlug(String slug, User user) {
    return articleQueryService.findBySlug(slug, user);
  }

  /**
   * Updates an existing article.
   *
   * @param slug the article slug
   * @param updateArticleParam the update parameters
   * @param user the authenticated user
   * @return the updated article data
   * @throws ResourceNotFoundException if the article is not found
   * @throws NoAuthorizationException if the user is not authorized to update the article
   */
  public ArticleData updateArticle(String slug, UpdateArticleParam updateArticleParam, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    if (!AuthorizationService.canWriteArticle(user, article)) {
      throw new NoAuthorizationException();
    }

    Article updatedArticle = articleCommandService.updateArticle(article, updateArticleParam);
    return articleQueryService
        .findBySlug(updatedArticle.getSlug(), user)
        .orElseThrow(ResourceNotFoundException::new);
  }

  /**
   * Deletes an article.
   *
   * @param slug the article slug
   * @param user the authenticated user
   * @throws ResourceNotFoundException if the article is not found
   * @throws NoAuthorizationException if the user is not authorized to delete the article
   */
  public void deleteArticle(String slug, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    if (!AuthorizationService.canWriteArticle(user, article)) {
      throw new NoAuthorizationException();
    }

    articleRepository.remove(article);
  }

  /**
   * Favorites an article for the given user.
   *
   * @param slug the article slug
   * @param user the authenticated user
   * @return the article data with updated favorite status
   * @throws ResourceNotFoundException if the article is not found
   */
  public ArticleData favoriteArticle(String slug, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    ArticleFavorite articleFavorite = new ArticleFavorite(article.getId(), user.getId());
    articleFavoriteRepository.save(articleFavorite);

    return articleQueryService
        .findById(article.getId(), user)
        .orElseThrow(ResourceNotFoundException::new);
  }

  /**
   * Unfavorites an article for the given user.
   *
   * @param slug the article slug
   * @param user the authenticated user
   * @return the article data with updated favorite status
   * @throws ResourceNotFoundException if the article is not found
   */
  public ArticleData unfavoriteArticle(String slug, User user) {
    Article article =
        articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);

    articleFavoriteRepository
        .find(article.getId(), user.getId())
        .ifPresent(articleFavoriteRepository::remove);

    return articleQueryService
        .findById(article.getId(), user)
        .orElseThrow(ResourceNotFoundException::new);
  }

  /**
   * Gets the underlying article entity by slug.
   * This is useful for GraphQL mutations that need to pass the article as local context.
   *
   * @param slug the article slug
   * @return the article entity
   * @throws ResourceNotFoundException if the article is not found
   */
  public Article getArticleEntityBySlug(String slug) {
    return articleRepository.findBySlug(slug).orElseThrow(ResourceNotFoundException::new);
  }
}
