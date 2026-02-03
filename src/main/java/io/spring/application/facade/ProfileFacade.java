package io.spring.application.facade;

import io.spring.api.exception.ResourceNotFoundException;
import io.spring.application.ProfileQueryService;
import io.spring.application.data.ProfileData;
import io.spring.core.user.FollowRelation;
import io.spring.core.user.User;
import io.spring.core.user.UserRepository;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Facade service that consolidates profile-related business logic for both REST and GraphQL APIs.
 * This follows the Facade pattern to provide a unified interface for profile operations,
 * eliminating code duplication between the two API layers.
 */
@Service
@AllArgsConstructor
public class ProfileFacade {

  private final ProfileQueryService profileQueryService;
  private final UserRepository userRepository;

  /**
   * Retrieves a user's profile by username.
   *
   * @param username the username to look up
   * @param currentUser the current authenticated user (can be null for anonymous access)
   * @return the profile data if found
   */
  public Optional<ProfileData> getProfile(String username, User currentUser) {
    return profileQueryService.findByUsername(username, currentUser);
  }

  /**
   * Follows a user.
   *
   * @param username the username of the user to follow
   * @param currentUser the authenticated user who wants to follow
   * @return the profile data of the followed user
   * @throws ResourceNotFoundException if the target user is not found
   */
  public ProfileData followUser(String username, User currentUser) {
    User target =
        userRepository.findByUsername(username).orElseThrow(ResourceNotFoundException::new);

    FollowRelation followRelation = new FollowRelation(currentUser.getId(), target.getId());
    userRepository.saveRelation(followRelation);

    return profileQueryService
        .findByUsername(username, currentUser)
        .orElseThrow(ResourceNotFoundException::new);
  }

  /**
   * Unfollows a user.
   *
   * @param username the username of the user to unfollow
   * @param currentUser the authenticated user who wants to unfollow
   * @return the profile data of the unfollowed user
   * @throws ResourceNotFoundException if the target user or follow relation is not found
   */
  public ProfileData unfollowUser(String username, User currentUser) {
    User target =
        userRepository.findByUsername(username).orElseThrow(ResourceNotFoundException::new);

    FollowRelation relation =
        userRepository
            .findRelation(currentUser.getId(), target.getId())
            .orElseThrow(ResourceNotFoundException::new);

    userRepository.removeRelation(relation);

    return profileQueryService
        .findByUsername(username, currentUser)
        .orElseThrow(ResourceNotFoundException::new);
  }
}
