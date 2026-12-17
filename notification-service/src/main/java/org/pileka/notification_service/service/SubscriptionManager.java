package org.pileka.notification_service.service;

import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.birdwatching_exception_commons.exception.ReferredEntityDoesntExistException;
import org.pileka.birdwatching_inter_service_clients_commons.client.BirdClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.pileka.notification_service.dto.SubscriptionRequest;
import org.pileka.notification_service.dto.SubscriptionFilter;
import org.pileka.notification_service.dto.ResponseSubscriptionDTO;
import org.pileka.notification_service.model.Subscription;
import org.pileka.notification_service.store.Subscriptions;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SubscriptionManager {
    private final Subscriptions subscriptions;
    private final MongoOperations mongo;
    private final BirdClient birds;
    private final UserClient users;

    public ResponseSubscriptionDTO create(SubscriptionRequest input, Authentication actor) {
        long userId = owner(actor, input.userId());
        if (!users.userExists(userId)) {
            throw new ReferredEntityDoesntExistException("User does not exist");
        }
        if (!birds.birdExists(input.birdId())) {
            throw new ReferredEntityDoesntExistException("Bird does not exist");
        }
        try {
            return response(subscriptions.insert(new Subscription(
                    ThreadLocalRandom.current().nextLong(1, 1L << 53), userId, input.birdId(), LocalDateTime.now())));
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already subscribed");
        }
    }

    public Page<ResponseSubscriptionDTO> get(SubscriptionFilter filter, Pageable page, Authentication actor) {
        Criteria criteria = Criteria.where("userId").is(owner(actor, filter.getUserId()));
        if (filter.getBirdId() != null) criteria = criteria.and("birdId").is(filter.getBirdId());
        if (filter.getCreatedAfter() != null || filter.getCreatedBefore() != null) {
            criteria = criteria.and("createdAt");
            if (filter.getCreatedAfter() != null) criteria.gte(filter.getCreatedAfter());
            if (filter.getCreatedBefore() != null) criteria.lte(filter.getCreatedBefore());
        }
        Query query = Query.query(criteria);
        var results = mongo.find(Query.of(query).with(page), Subscription.class);
        return PageableExecutionUtils.getPage(results, page, () -> mongo.count(query, Subscription.class))
                .map(SubscriptionManager::response);
    }

    public ResponseSubscriptionDTO getById(long id, Authentication actor) {
        return response(owned(id, actor));
    }

    public ResponseSubscriptionDTO delete(long id, Authentication actor) {
        Subscription subscription = owned(id, actor);
        subscriptions.delete(subscription);
        return response(subscription);
    }

    private Subscription owned(long id, Authentication actor) {
        Subscription subscription = subscriptions.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException("Subscription not found"));
        owner(actor, subscription.getUserId());
        return subscription;
    }

    private static ResponseSubscriptionDTO response(Subscription subscription) {
        return new ResponseSubscriptionDTO(subscription.getId(), subscription.getUserId(), subscription.getBirdId());
    }

    private long owner(Authentication actor, Long requested) {
        if (requested == null) return Long.parseLong(actor.getName());
        if (requested.toString().equals(actor.getName())
                || actor.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return requested;
        }
        throw new AccessDeniedException("Only the subscriber or an administrator can do this");
    }
}
