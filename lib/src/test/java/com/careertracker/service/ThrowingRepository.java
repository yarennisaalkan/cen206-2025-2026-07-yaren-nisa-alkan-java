package com.careertracker.service;

import com.careertracker.model.BaseEntity;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import java.util.List;

/**
 * A test-only {@link IRepository} implementation that always throws {@link RepositoryException}.
 *
 * <p>Used to exercise the exception-handling (catch) paths in service classes
 * without requiring Mockito or a real storage backend.</p>
 *
 * @param <T> the entity type
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ThrowingRepository<T extends BaseEntity> implements IRepository<T> {

  /**
   * Always throws RepositoryException.
   *
   * @param entity ignored
   * @throws RepositoryException always
   */
  @Override
  public void save(T entity) throws RepositoryException {
    throw new RepositoryException("forced save failure");
  }

  /**
   * Always throws RepositoryException.
   *
   * @param id ignored
   * @return never returns
   * @throws RepositoryException always
   */
  @Override
  public T findById(int id) throws RepositoryException {
    throw new RepositoryException("forced findById failure");
  }

  /**
   * Always throws RepositoryException.
   *
   * @return never returns
   * @throws RepositoryException always
   */
  @Override
  public List<T> findAll() throws RepositoryException {
    throw new RepositoryException("forced findAll failure");
  }

  /**
   * Always throws RepositoryException.
   *
   * @param entity ignored
   * @throws RepositoryException always
   */
  @Override
  public void update(T entity) throws RepositoryException {
    throw new RepositoryException("forced update failure");
  }

  /**
   * Always throws RepositoryException.
   *
   * @param id ignored
   * @throws RepositoryException always
   */
  @Override
  public void delete(int id) throws RepositoryException {
    throw new RepositoryException("forced delete failure");
  }
}
