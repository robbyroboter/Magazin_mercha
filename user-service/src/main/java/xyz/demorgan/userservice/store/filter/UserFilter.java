package xyz.demorgan.userservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import xyz.demorgan.userservice.store.entity.User;

import java.util.Set;
import java.util.UUID;

public record UserFilter(UUID userId,
                         String usernameStarts, String usernameContains,
                         String nameStarts, String nameContains,
                         String email,
                         String phone,
                         Set<String> roleNames) {

    public Specification<User> toSpecification() {
        return Specification.allOf(idSpec())
                .and(usernameStartsSpec())
                .and(usernameContainsSpec())
                .and(nameStartsSpec())
                .and(nameContainsSpec())
                .and(emailStartsSpec())
                .and(phoneStartsSpec())
                .and(roleNamesSpec());
    }

    private Specification<User> idSpec() {
        return ((root, query, cb) -> userId != null
                ? cb.equal(root.get("userId"), userId)
                : null);
    }

    private Specification<User> usernameStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(usernameStarts)
                ? cb.like(cb.lower(root.get("username")), usernameStarts.toLowerCase() + "%")
                : null);
    }

    private Specification<User> usernameContainsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(usernameContains)
                ? cb.like(cb.lower(root.get("username")), "%" + usernameContains.toLowerCase() + "%")
                : null);
    }

    private Specification<User> nameStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(nameStarts)
                ? cb.like(cb.lower(root.get("name")), nameStarts.toLowerCase() + "%")
                : null);
    }

    private Specification<User> nameContainsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(nameContains)
                ? cb.like(cb.lower(root.get("name")), "%" + nameContains.toLowerCase() + "%")
                : null);
    }

    private Specification<User> emailStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(email)
                ? cb.like(cb.lower(root.get("email")), email.toLowerCase() + "%")
                : null);
    }

    private Specification<User> phoneStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(phone)
                ? cb.like(cb.lower(root.get("phone")), phone.toLowerCase() + "%")
                : null);
    }

    private Specification<User> roleNamesSpec() {
        return (root, query, cb) ->
                roleNames != null && !roleNames.isEmpty()
                ? root.get("category").in(roleNames)
                : null;
    }

}
