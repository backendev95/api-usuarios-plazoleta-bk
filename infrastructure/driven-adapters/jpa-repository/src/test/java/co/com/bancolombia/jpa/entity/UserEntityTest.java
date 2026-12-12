package co.com.bancolombia.jpa.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserEntityTest {

    @Test
    void onCreateSetsCreationAndUpdateDates() {
        UserEntity entity = new UserEntity();

        entity.onCreate();

        assertNotNull(entity.getCreateAt());
        assertEquals(entity.getCreateAt(), entity.getUpdateAt());
    }

    @Test
    void onUpdateRefreshesOnlyUpdateDate() {
        UserEntity entity = new UserEntity();
        LocalDateTime created = LocalDateTime.of(2020, 1, 1, 0, 0);
        entity.setCreateAt(created);
        entity.setUpdateAt(created);

        entity.onUpdate();

        assertEquals(created, entity.getCreateAt());
        assertTrue(entity.getUpdateAt().isAfter(created));
    }
}
