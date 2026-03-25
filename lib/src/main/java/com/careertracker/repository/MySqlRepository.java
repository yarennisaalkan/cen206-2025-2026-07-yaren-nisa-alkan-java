/**
 * @file MySqlRepository.java
 * @brief MySQL JDBC repository implementation.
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
 * MySQL JDBC repository implementation.
 *
 * <p>In unit tests, uses H2 in MySQL-compatibility mode to avoid Docker dependency.
 * In production, connects to a real MySQL server via Docker Compose.</p>
 *
 * @param <T> the entity type (must extend BaseEntity)
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class MySqlRepository<T extends BaseEntity> implements IRepository<T> {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(MySqlRepository.class);

  /** Production MySQL JDBC URL read from system properties or environment. */
  public static final String DEFAULT_URL =
      "jdbc:mysql://localhost:3306/careertracker_db"
      + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

  /** JDBC URL for this repository instance. */
  private final String jdbcUrl;

  /** JDBC username. */
  private final String dbUser;

  /** JDBC password. */
  private final String dbPassword;

  /** Entity class for reflection. */
  private final Class<T> entityClass;

  /** Table name derived from class name. */
  private final String tableName;

  /**
   * Constructs a MySqlRepository using provided JDBC credentials.
   *
   * @param entityClass the entity class
   * @param jdbcUrl     the JDBC URL (production or test H2 URL)
   * @param user        the database user
   * @param password    the database password
   * @throws RepositoryException if table creation fails
   */
  public MySqlRepository(Class<T> entityClass, String jdbcUrl,
      String user, String password) throws RepositoryException {
    this.entityClass = entityClass;
    this.jdbcUrl = jdbcUrl;
    this.dbUser = user;
    this.dbPassword = password;
    this.tableName = entityClass.getSimpleName().toLowerCase();
    createTable();
  }

  /**
   * Creates the entity table if it does not exist.
   *
   * @throws RepositoryException if SQL fails
   */
  private void createTable() throws RepositoryException {
    String sql = "CREATE TABLE IF NOT EXISTS " + tableName
        + " (id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
        + " data TEXT NOT NULL)";
    Connection conn = null;
    try {
      conn = getConnection();
      Statement stmt = conn.createStatement();
      try {
        stmt.execute(sql);
      } finally {
        stmt.close();
      }
    } catch (SQLException e) {
      throw new RepositoryException("Failed to create MySQL table: " + tableName, e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Opens a JDBC connection.
   *
   * @return open Connection
   * @throws SQLException if connection fails
   */
  private Connection getConnection() throws SQLException {
    return DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);
  }

  /**
   * Saves a new entity.
   *
   * @param entity the entity to save
   * @throws RepositoryException if SQL fails
   */
  @Override
  public void save(T entity) throws RepositoryException {
    String sql = "INSERT INTO " + tableName + " (data) VALUES (?)";
    Connection conn = null;
    try {
      conn = getConnection();
      PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      try {
        ps.setString(1, serializeToText(entity));
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        try {
          if (rs.next()) {
            entity.setId(rs.getInt(1));
          }
        } finally {
          rs.close();
        }
      } finally {
        ps.close();
      }
    } catch (SQLException | IllegalAccessException e) {
      throw new RepositoryException("MySQL save failed for " + tableName, e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Finds entity by id.
   *
   * @param id the entity id
   * @return found entity or null
   * @throws RepositoryException if SQL fails
   */
  @Override
  public T findById(int id) throws RepositoryException {
    String sql = "SELECT id, data FROM " + tableName + " WHERE id = ?";
    Connection conn = null;
    try {
      conn = getConnection();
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
      throw new RepositoryException("MySQL findById failed for id=" + id, e);
    } finally {
      closeQuietly(conn);
    }
    return null;
  }

  /**
   * Returns all entities.
   *
   * @return list of all entities
   * @throws RepositoryException if SQL fails
   */
  @Override
  public List<T> findAll() throws RepositoryException {
    List<T> result = new ArrayList<>();
    String sql = "SELECT id, data FROM " + tableName;
    Connection conn = null;
    try {
      conn = getConnection();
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
      throw new RepositoryException("MySQL findAll failed for " + tableName, e);
    } finally {
      closeQuietly(conn);
    }
    return result;
  }

  /**
   * Updates an entity.
   *
   * @param entity the entity with updated values
   * @throws RepositoryException if SQL fails or entity not found
   */
  @Override
  public void update(T entity) throws RepositoryException {
    String sql = "UPDATE " + tableName + " SET data = ? WHERE id = ?";
    Connection conn = null;
    try {
      conn = getConnection();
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
      throw new RepositoryException("MySQL update failed for id=" + entity.getId(), e);
    } finally {
      closeQuietly(conn);
    }
  }

  /**
   * Deletes an entity by id.
   *
   * @param id the entity id to delete
   * @throws RepositoryException if SQL fails or entity not found
   */
  @Override
  public void delete(int id) throws RepositoryException {
    String sql = "DELETE FROM " + tableName + " WHERE id = ?";
    Connection conn = null;
    try {
      conn = getConnection();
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
      throw new RepositoryException("MySQL delete failed for id=" + id, e);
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
   * Serializes entity fields to "fieldName=value;" text.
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
   * Deserializes text back into entity.
   *
   * @param data the serialized text
   * @return reconstructed entity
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
      throw new RepositoryException("Failed to deserialize MySQL entity", e);
    }
  }

  /**
   * Sets a field value using reflection.
   *
   * @param entity    target entity
   * @param fieldName field name
   * @param value     string value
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
   * Converts string value to the correct Java type and sets the field.
   *
   * @param entity the target entity
   * @param field  the field to set
   * @param value  the string value
   * @throws IllegalAccessException if field is inaccessible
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
