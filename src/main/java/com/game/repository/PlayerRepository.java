package com.game.repository;

import com.game.common.annotation.Component;
import com.game.entity.Player;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PlayerRepository implements Repository<Player> {
    private final SessionFactory sessionFactory;

    @Override
    public Optional<Player> findById(long id) {
        return sessionFactory.fromTransaction(session -> {
            String hql = "SELECT p FROM Player p WHERE p.id = :id";
            Query<Player> query = session.createQuery(hql, Player.class);
            query.setParameter("id", id);
            return Optional.ofNullable(query.uniqueResult());
        });
    }

    @Override
    public List<Player> findAll(int pageNumber, int pageSize) {
        return sessionFactory.fromTransaction(session -> {
            String sql = "SELECT * FROM Player LIMIT :limit OFFSET :offset";
            Query<Player> query = session.createNativeQuery(sql, Player.class);
            query.setParameter("limit", pageSize);
            query.setParameter("offset", pageNumber * pageSize);
            return query.list();
        });
    }

    @Override
    public long getCount() {
        return sessionFactory.fromTransaction(session -> session
                .createNamedQuery("Player.getCount", Long.class)
                .uniqueResult()
        );
    }

    @Override
    public Player save(Player player) {
        return sessionFactory.fromTransaction(session -> {
            if (player.getId() == null) {
                session.persist(player);
                return player;
            } else {
                return session.merge(player);
            }
        });
    }

    @Override
    public void delete(Player player) {
        sessionFactory.inTransaction(session -> session.remove(player));
    }
}
