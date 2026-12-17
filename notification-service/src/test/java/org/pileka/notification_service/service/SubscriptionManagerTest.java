package org.pileka.notification_service.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.birdwatching_exception_commons.exception.ReferredEntityDoesntExistException;
import org.pileka.birdwatching_inter_service_clients_commons.client.BirdClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.pileka.notification_service.dto.SubscriptionRequest;
import org.pileka.notification_service.dto.SubscriptionFilter;
import org.pileka.notification_service.model.Subscription;
import org.pileka.notification_service.store.Subscriptions;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class SubscriptionManagerTest {
    private final Subscriptions repo = mock(Subscriptions.class);
    private final MongoOperations mongo = mock(MongoOperations.class);
    private final BirdClient birds = mock(BirdClient.class);
    private final UserClient users = mock(UserClient.class);
    private final SubscriptionManager service = new SubscriptionManager(repo, mongo, birds, users);
    private final UsernamePasswordAuthenticationToken user = new UsernamePasswordAuthenticationToken(
            "7", null, AuthorityUtils.createAuthorityList("ROLE_USER"));
    private final SubscriptionRequest follow = new SubscriptionRequest(null, 21);

    @BeforeEach
    void existingReferences() {
        when(users.userExists(7)).thenReturn(true);
        when(birds.birdExists(21)).thenReturn(true);
    }

    @Test
    void usesJwtSubjectWhenUserIsOmitted() {
        when(repo.insert(any(Subscription.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.create(follow, user);
        assertThat(result.userId()).isEqualTo(7);
        assertThat(result.birdId()).isEqualTo(21);
        assertThat(result.id()).isPositive();
    }

    @Test
    void refusesToImpersonateAnotherUserBeforeCallingServices() {
        assertThatThrownBy(() -> service.create(new SubscriptionRequest(12L, 21), user))
                .isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(repo, users, birds);
    }

    @Test
    void missingBirdPreventsInsert() {
        assertThatThrownBy(() -> service.create(new SubscriptionRequest(null, 22), user))
                .isInstanceOf(ReferredEntityDoesntExistException.class);
        verifyNoInteractions(repo);
    }

    @Test
    void missingUserPreventsInsert() {
        when(users.userExists(7)).thenReturn(false);
        assertThatThrownBy(() -> service.create(follow, user))
                .isInstanceOf(ReferredEntityDoesntExistException.class);
        verifyNoInteractions(repo, birds);
    }

    @Test
    void concurrentDuplicateBecomesConflict() {
        when(repo.insert(any(Subscription.class))).thenThrow(new DuplicateKeyException("duplicate"));
        assertThatThrownBy(() -> service.create(follow, user))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(409));
    }

    @Test
    void filtersOnOwnerAndBirdByDefault() {
        SubscriptionFilter filter = new SubscriptionFilter();
        filter.setBirdId(21L);
        when(mongo.find(any(Query.class), eq(Subscription.class))).thenReturn(List.of(new Subscription(1L,7L,21L,null)));
        var result = service.get(filter, PageRequest.of(0,20), user);
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(mongo).find(argThat(q -> Long.valueOf(7).equals(q.getQueryObject().get("userId"))
                && Long.valueOf(21).equals(q.getQueryObject().get("birdId"))), eq(Subscription.class));
    }

    @Test
    void onlyOwnerOrAdminMayReadAndDelete() {
        var sub = new Subscription(2L,12L,21L,null);
        when(repo.findById(sub.getId())).thenReturn(Optional.of(sub));
        assertThatThrownBy(() -> service.getById(sub.getId(), user)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.delete(sub.getId(), user)).isInstanceOf(AccessDeniedException.class);
        verify(repo, never()).delete(any(Subscription.class));
        var admin = new UsernamePasswordAuthenticationToken("9",null, AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        assertThat(service.delete(sub.getId(), admin).id()).isEqualTo(sub.getId());
        verify(repo).delete(sub);
    }

    @Test
    void absentSubscriptionIsNotFound() {
        assertThatThrownBy(() -> service.getById(44L, user)).isInstanceOf(EntityDoesntExistException.class);
    }
}
