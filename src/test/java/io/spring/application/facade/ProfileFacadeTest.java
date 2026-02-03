package io.spring.application.facade;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import io.spring.api.exception.ResourceNotFoundException;
import io.spring.application.ProfileQueryService;
import io.spring.application.data.ProfileData;
import io.spring.core.user.FollowRelation;
import io.spring.core.user.User;
import io.spring.core.user.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ProfileFacadeTest {

  @Mock private ProfileQueryService profileQueryService;
  @Mock private UserRepository userRepository;

  private ProfileFacade profileFacade;
  private User currentUser;
  private User targetUser;
  private ProfileData profileData;

  @BeforeEach
  void setUp() {
    profileFacade = new ProfileFacade(profileQueryService, userRepository);

    currentUser = new User("current@test.com", "currentuser", "password", "bio", "image");
    targetUser = new User("target@test.com", "targetuser", "password", "target bio", "target image");
    profileData =
        new ProfileData(
            targetUser.getId(),
            targetUser.getUsername(),
            targetUser.getBio(),
            targetUser.getImage(),
            false);
  }

  @Test
  void getProfile_shouldReturnProfileData() {
    when(profileQueryService.findByUsername(eq(targetUser.getUsername()), eq(currentUser)))
        .thenReturn(Optional.of(profileData));

    Optional<ProfileData> result = profileFacade.getProfile(targetUser.getUsername(), currentUser);

    assertTrue(result.isPresent());
    assertEquals(profileData.getUsername(), result.get().getUsername());
  }

  @Test
  void getProfile_shouldReturnEmpty_whenUserNotFound() {
    when(profileQueryService.findByUsername(any(), any())).thenReturn(Optional.empty());

    Optional<ProfileData> result = profileFacade.getProfile("non-existent", currentUser);

    assertFalse(result.isPresent());
  }

  @Test
  void followUser_shouldSaveRelationAndReturnProfileData() {
    when(userRepository.findByUsername(eq(targetUser.getUsername())))
        .thenReturn(Optional.of(targetUser));
    when(profileQueryService.findByUsername(eq(targetUser.getUsername()), eq(currentUser)))
        .thenReturn(Optional.of(profileData));

    ProfileData result = profileFacade.followUser(targetUser.getUsername(), currentUser);

    assertNotNull(result);
    assertEquals(profileData.getUsername(), result.getUsername());
    verify(userRepository).saveRelation(any(FollowRelation.class));
  }

  @Test
  void followUser_shouldThrowResourceNotFoundException_whenTargetUserNotFound() {
    when(userRepository.findByUsername(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> profileFacade.followUser("non-existent", currentUser));
  }

  @Test
  void unfollowUser_shouldRemoveRelationAndReturnProfileData() {
    FollowRelation relation = new FollowRelation(currentUser.getId(), targetUser.getId());

    when(userRepository.findByUsername(eq(targetUser.getUsername())))
        .thenReturn(Optional.of(targetUser));
    when(userRepository.findRelation(eq(currentUser.getId()), eq(targetUser.getId())))
        .thenReturn(Optional.of(relation));
    when(profileQueryService.findByUsername(eq(targetUser.getUsername()), eq(currentUser)))
        .thenReturn(Optional.of(profileData));

    ProfileData result = profileFacade.unfollowUser(targetUser.getUsername(), currentUser);

    assertNotNull(result);
    assertEquals(profileData.getUsername(), result.getUsername());
    verify(userRepository).removeRelation(eq(relation));
  }

  @Test
  void unfollowUser_shouldThrowResourceNotFoundException_whenTargetUserNotFound() {
    when(userRepository.findByUsername(any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> profileFacade.unfollowUser("non-existent", currentUser));
  }

  @Test
  void unfollowUser_shouldThrowResourceNotFoundException_whenRelationNotFound() {
    when(userRepository.findByUsername(eq(targetUser.getUsername())))
        .thenReturn(Optional.of(targetUser));
    when(userRepository.findRelation(any(), any())).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class,
        () -> profileFacade.unfollowUser(targetUser.getUsername(), currentUser));
  }
}
