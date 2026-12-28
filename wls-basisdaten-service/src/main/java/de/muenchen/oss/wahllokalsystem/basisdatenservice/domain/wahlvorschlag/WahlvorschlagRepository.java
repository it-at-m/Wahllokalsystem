package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlvorschlag;

import java.util.UUID;
import org.springframework.data.repository.CrudRepository;

public interface WahlvorschlagRepository extends CrudRepository<Wahlvorschlag, UUID> {

  @Override
  <S extends Wahlvorschlag> S save(S entity);

  @Override
  <S extends Wahlvorschlag> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  void deleteById(UUID id);

  @Override
  void delete(Wahlvorschlag entity);

  @Override
  void deleteAllById(Iterable<? extends UUID> uuids);

  @Override
  void deleteAll(Iterable<? extends Wahlvorschlag> entities);

  @Override
  void deleteAll();
}
