package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenericServiceImplTest {

    @Mock
    JpaRepository<TestEntity, Long> repository;

    private TestGenericService service;

    @BeforeEach
    void setUp() {
        service = new TestGenericService(repository);
    }

    @Test
    void create_success() {
        TestEntity entity = new TestEntity(null, "valid");
        when(repository.save(entity)).thenReturn(entity);

        assertSame(entity, service.create(entity));
        verify(repository).save(entity);
    }

    @Test
    void create_rejectsIdentifier() {
        TestEntity entity = new TestEntity(1L, "valid");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.create(entity)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void create_rejectsInvalidEntity() {
        TestEntity entity = new TestEntity(null, "");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.create(entity)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void findById_success() {
        TestEntity entity = new TestEntity(1L, "test");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        assertSame(entity, service.findById(1L));
    }

    @Test
    void findById_notFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void findAll_delegatesToRepository() {
        List<TestEntity> entities = List.of(new TestEntity(1L, "test"));
        when(repository.findAll()).thenReturn(entities);

        assertEquals(entities, service.findAll());
    }

    @Test
    void update_success() {
        TestEntity existing = new TestEntity(1L, "old");
        TestEntity source = new TestEntity(1L, "new");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        assertSame(existing, service.update(1L, source));
        assertEquals("new", existing.name);
        verify(repository).save(existing);
    }

    @Test
    void update_rejectsInvalidEntity() {
        TestEntity existing = new TestEntity(1L, "old");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        TestEntity entity = new TestEntity(1L, "");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.update(1L, entity)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void delete_success() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_notFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
        verify(repository, never()).deleteById(any());
    }

    private static class TestEntity {
        private Long id;
        private String name;

        TestEntity(Long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    private static class TestGenericService extends GenericServiceImpl<TestEntity, Long> {
        private final JpaRepository<TestEntity, Long> repository;

        TestGenericService(JpaRepository<TestEntity, Long> repository) {
            this.repository = repository;
        }

        @Override protected JpaRepository<TestEntity, Long> getRepository() { return repository; }
        @Override protected String getEntityName() { return "TestEntity"; }
        @Override protected Long getId(TestEntity entity) { return entity.id; }
        @Override protected void setFields(TestEntity source, TestEntity target) {
            target.name = source.name;
        }
        @Override public boolean check(TestEntity entity, boolean isNew) {
            return entity != null && entity.name != null && !entity.name.isBlank();
        }
    }
}
