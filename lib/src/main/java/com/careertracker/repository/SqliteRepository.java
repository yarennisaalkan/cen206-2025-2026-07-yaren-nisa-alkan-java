/**
 * @file SqliteRepository.java
 * @brief SQLite JDBC repository implementation.
 */
package com.careertracker.repository;

import com.careertracker.model.BaseEntity;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SQLite JDBC repository implementation.
 *
 * <p>Uses a dynamic field-to-column mapping based on the entity class.
 * Each entity class gets its own table named after the class name in lowercase.</p>
 *
 * @param <T> the entity type (must extend BaseEntity)
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class SqliteRepository<T extends BaseEntity> implements IRepository<T> {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(SqliteRepository.class);

  /** JDBC URL for the SQLite database. */
  private final String jdbcUrl;

  /** The entity class for reflection-based mapping. */
  private final Class<T> entityClass;

  /** Table name derived from the entity class name. */
  private final String tableName;

  /**
   * Constructs a SqliteRepository with the given entity class and JDBC URL.
   *
   * @param entityClass the entity class
   * @param jdbcUrl     the JDBC connection URL (use ":memory:" for tests)
   * @throws RepositoryException if table creation fails
   */
  public SqliteRepository(Class<T> entityClass, String jdbcUrl) throws RepositoryException {
    this.entityClass = entityClass;
    this.jdbcUrl = jdbcUrl;
    this.tableName = entityClass.getSimpleName().toLowerCase();
    createTable();
  }

  /**
   * Creates the entity table if it does not exist.
   *
   * @throws RepositoryException if SQL execution fails
   */
  private void createTable() throws RepositoryException {
    String sql = "CREATE TABLE IF NOT EXISTS " + tableName
        + " (id INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " data TEXT NOT NULL)";
    Connection conn = null;
    try {
      conn = DriverManager.getConnection(jdbcUrl);
      Statement stmt = conn.createStatement();
      try {
        stmt.execute(sql);
        LOGGER.debug("Table '{}' ensured in SQLite.", tableName);
      } finally {
        stmt.close();
      }
    } catch (SQLException e) {
      throw new RepositoryException("Failed to create table: " + tableName, e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Saves an entity by serializing its fields to a simple key=value text format.
   *
   * @param entity the entity to save
   * @throws RepositoryException if the SQL operation fails
   */
  @Override
  public void save(T entity) throws RepositoryException {
    String sql = "INSERT INTO " + tableName + " (data) VALUES (?)";
    Connection conn = null;
    try {
      conn = DriverManager.getConnection(jdbcUrl);
      PreparedStatement ps = conn.prepareStatement(sql);
      try {
        ps.setString(1, serializeToText(entity));
        ps.executeUpdate();
        Statement idStmt = conn.createStatement();
        try {
          ResultSet rs = idStmt.executeQuery("SELECT last_insert_rowid()");
          try {
            if (rs.next()) {
              entity.setId(rs.getInt(1));
            }
          } finally {
            rs.close();
          }
        } finally {
          idStmt.close();
        }
      } finally {
        ps.close();
      }
    } catch (SQLException | IllegalAccessException e) {
      throw new RepositoryException("SQLite save failed for " + tableName, e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Finds an entity by id.
   *
   * @param id the entity id
   * @return the found entity or null
   * @throws RepositoryException if the SQL operation fails
   */
  @Override
  public T findById(int id) throws RepositoryException {
    String sql = "SELECT id, data FROM " + tableName + " WHERE id = ?";
    Connection conn = null;
    try {
      conn = DriverManager.getConnection(jdbcUrl);
      PreparedStatement ps = conn.prepareStatement(sql);
      try {
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        try {
          if (rs.next()) {
            T entity = deserializeFromText(rs.getString("data"));
            entity.setId(rs.getInt("id"));
            return entity;
          }
        } finally {
          rs.close();
        }
      } finally {
        ps.close();
      }
    } catch (SQLException e) {
      throw new RepositoryException("SQLite findById failed for id=" + id, e);
    } finally {
      closeQuietly(conn);
    }
    return null;
  }

  /**
   * Returns all stored entities.
   *
   * @return list of all entities
   * @throws RepositoryException if the SQL operation fails
   */
  @Override
  public List<T> findAll() throws RepositoryException {
    List<T> result = new ArrayList<>();
    String sql = "SELECT id, data FROM " + tableName;
    Connection conn = null;
    try {
      conn = DriverManager.getConnection(jdbcUrl);
      Statement stmt = conn.createStatement();
      try {
        ResultSet rs = stmt.executeQuery(sql);
        try {
          while (rs.next()) {
            T entity = deserializeFromText(rs.getString("data"));
            entity.setId(rs.getInt("id"));
            result.add(entity);
          }
        } finally {
          rs.close();
        }
      } finally {
        stmt.close();
      }
    } catch (SQLException e) {
      throw new RepositoryException("SQLite findAll failed for " + tableName, e);
    } finally {
      closeQuietly(conn);
    }
    return result;
  }

  /**
   * Updates an entity by id.
   *
   * @param entity the entity with updated values
   * @throws RepositoryException if the SQL operation fails
   */
  @Override
  public void update(T entity) throws RepositoryException {
    String sql = "UPDATE " + tableName + " SET data = ? WHERE id = ?";
    Connection conn = null;
    try {
      conn = DriverManager.getConnection(jdbcUrl);
      PreparedStatement ps = conn.prepareStatement(sql);
      try {
        ps.setString(1, serializeToText(entity));
        ps.setInt(2, entity.getId());
        int rows = ps.executeUpdate();
        if (rows == 0) {
          throw new RepositoryException("Entity not found for update: id=" + entity.getId());
        }
      } finally {
        ps.close();
      }
    } catch (SQLException | IllegalAccessException e) {
      throw new RepositoryException("SQLite update failed for id=" + entity.getId(), e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Deletes an entity by id.
   *
   * @param id the entity id to delete
   * @throws RepositoryException if the SQL operation fails
   */
  @Override
  public void delete(int id) throws RepositoryException {
    String sql = "DELETE FROM " + tableName + " WHERE id = ?";
    Connection conn = null;
    try {
      conn = DriverManager.getConnection(jdbcUrl);
      PreparedStatement ps = conn.prepareStatement(sql);
      try {
        ps.setInt(1, id);
        int rows = ps.executeUpdate();
        if (rows == 0) {
          throw new RepositoryException("Entity not found for delete: id=" + id);
        }
      } finally {
        ps.close();
      }
    } catch (SQLException e) {
      throw new RepositoryException("SQLite delete failed for id=" + id, e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Closes a Connection silently, logging any SQLException instead of rethrowing.
   *
   * <p>Package-private for unit-test access.</p>
   *
   * @param conn the connection to close (may be null)
   */
  static void closeQuietly(Connection conn) {
    if (conn != null) {
      try {
        conn.close();
      } catch (SQLException e) {
        LOGGER.warn("Failed to close connection", e);
      }
    }
  }

  /**
   * Serializes entity fields to a simple "field=value;" text format.
   *
   * @param entity the entity to serialize
   * @return serialized string
   * @throws IllegalAccessException if reflection access fails
   */
  private String serializeToText(T entity) throws IllegalAccessException {
    StringBuilder sb = new StringBuilder();
    for (Class<?> cls = entityClass; cls != null; cls = cls.getSuperclass()) {
      for (Field field : cls.getDeclaredFields()) {
        if (Modifier.isStatic(field.getModifiers())) {
          continue;
        }
        field.setAccessible(true);
        Object val = field.get(entity);
        sb.append(field.getName()).append("=").append(val).append(";");
      }
    }
    return sb.toString();
  }

  /**
   * Deserializes a text string back into an entity using reflection.
   *
   * @param data the serialized text
   * @return reconstructed entity (fields set via reflection)
   * @throws RepositoryException if instantiation fails
   */
  private T deserializeFromText(String data) throws RepositoryException {
    try {
      T entity = entityClass.getDeclaredConstructor().newInstance();
      for (String part : data.split(";")) {
        if (part.isEmpty()) {
          continue;
        }
        int eq = part.indexOf('=');
        if (eq < 0) {
          continue;
        }
        String fieldName = part.substring(0, eq);
        String value = part.substring(eq + 1);
        setFieldValue(entity, fieldName, value);
      }
      return entity;
    } catch (ReflectiveOperationException e) {
      throw new RepositoryException("Failed to deserialize entity", e);
    }
  }

  /**
   * Sets a field value on an entity using reflection.
   *
   * @param entity    the target entity
   * @param fieldName the field name
   * @param value     the string value to convert and set
   */
  private void setFieldValue(T entity, String fieldName, String value) {
    for (Class<?> cls = entityClass; cls != null; cls = cls.getSuperclass()) {
      for (Field field : cls.getDeclaredFields()) {
        if (field.getName().equals(fieldName)) {
          field.setAccessible(true);
          try {
            setTypedValue(entity, field, value);
          } catch (IllegalAccessException | IllegalArgumentException e) {
            LOGGER.warn("Could not set field {}: {}", fieldName, e.getMessage());
          }
          return;
        }
      }
    }
  }

  /**
   * Converts a string value to the appropriate field type and sets it.
   *
   * @param entity the target entity
   * @param field  the field to set
   * @param value  the string value
   * @throws IllegalAccessException if the field is not accessible
   */
  @SuppressWarnings({"unchecked", "rawtypes"})
  private void setTypedValue(T entity, Field field, String value)
      throws IllegalAccessException {
    if ("null".equals(value)) {
      field.set(entity, null);
      return;
    }
    Class<?> type = field.getType();
    if (type == int.class || type == Integer.class) {
      field.set(entity, Integer.parseInt(value));
    } else if (type == long.class || type == Long.class) {
      field.set(entity, Long.parseLong(value));
    } else if (type == double.class || type == Double.class) {
      field.set(entity, Double.parseDouble(value));
    } else if (type == boolean.class || type == Boolean.class) {
      field.set(entity, Boolean.parseBoolean(value));
    } else if (type == LocalDate.class) {
      field.set(entity, LocalDate.parse(value));
    } else if (type == LocalDateTime.class) {
      field.set(entity, LocalDateTime.parse(value));
    } else if (type.isEnum()) {
      field.set(entity, Enum.valueOf((Class<Enum>) type, value));
    } else {
      field.set(entity, value);
    }
  }
}
