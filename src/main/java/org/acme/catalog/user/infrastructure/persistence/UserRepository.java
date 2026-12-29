package org.acme.catalog.user.infrastructure.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Acces a la base de donnees pour les utilisateurs. */
@ApplicationScoped
public class UserRepository implements PanacheRepository<UserEntity> {


    public Optional<UserEntity> findByDiscordId(String discordId) {
        return find("discordId", discordId).firstResultOptional();
    }


    public boolean existsByDiscordId(String discordId) {
        return count("discordId", discordId) > 0;
    }

    public List<UserEntity> findPage(int page, int size, String name) {
        if (name == null || name.isBlank()) {
            return find("order by username, discordId")
                    .page(Page.of(page, size))
                    .list();
        }

        return find(
                "lower(username) like ?1 order by username, discordId",
                "%" + name.toLowerCase(Locale.ROOT).trim() + "%"
        ).page(Page.of(page, size)).list();
    }
}
