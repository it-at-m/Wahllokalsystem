package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlvorschlag;

import java.util.UUID;
import org.springframework.data.repository.CrudRepository;

public interface KandidatRepository extends CrudRepository<Kandidat, UUID> {

  @Override
  <S extends Kandidat> S save(S entity);

  @Override
  <S extends Kandidat> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  void deleteById(UUID id);

  @Override
  void delete(Kandidat entity);

  @Override
  void deleteAllById(Iterable<? extends UUID> strings);

  @Override
  void deleteAll(Iterable<? extends Kandidat> entities);

  @Override
  void deleteAll();
}
