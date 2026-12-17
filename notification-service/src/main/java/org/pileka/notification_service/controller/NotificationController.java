package org.pileka.notification_service.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.notification_service.model.Notification;
import org.pileka.notification_service.store.NotificationRepository;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.paths.notifications}")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {
    private final NotificationRepository inbox;
    private final MongoOperations mongo;

    @GetMapping
    public Page<Notification> list(Principal user, @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable page) {
        return inbox.findByUserId(Long.parseLong(user.getName()), page);
    }

    @GetMapping("/unread-count")
    public long unreadCount(Principal user) {
        return inbox.countByUserIdAndReadFalse(Long.parseLong(user.getName()));
    }

    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable String id, Principal user) {
        Query owned = Query.query(where("id").is(id).and("userId").is(Long.parseLong(user.getName())));
        if (mongo.updateFirst(owned, Update.update("read", true), Notification.class).getMatchedCount() == 0) {
            throw new EntityDoesntExistException("Notification not found");
        }
    }
}
