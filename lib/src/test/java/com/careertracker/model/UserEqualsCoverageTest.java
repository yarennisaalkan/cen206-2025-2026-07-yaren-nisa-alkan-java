package com.careertracker.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Targeted coverage tests for {@link User#equals} — exercises the
 * {@code username != null} false branch at L121.
 *
 * <p>The existing tests only call {@code equals()} on users whose {@code username}
 * field is non-null.  Creating two {@code User} instances with the default no-arg
 * constructor leaves {@code username == null}, which makes the condition
 * {@code username != null} evaluate to {@code false} — covering the previously
 * missed branch.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class UserEqualsCoverageTest {

  /**
   * Two User objects created with the default constructor both have
   * {@code username == null} and the same {@code id} (0 from BaseEntity default).
   *
   * <p>After {@code super.equals(obj)} passes (same id=0), the execution reaches
   * {@code return username != null && ...} — {@code username} is {@code null} so
   * the expression evaluates to {@code false}.  This covers the false branch
   * at L121 that was previously missed.</p>
   */
  @Test
  void equals_nullUsername_returnsFalse() {
    User user1 = new User();   // username=null, id=0
    User user2 = new User();   // username=null, id=0
    // super.equals passes (same id=0), then username!=null → false
    assertFalse(user1.equals(user2));
  }

  /**
   * Two User objects with the same non-null username compare as equal.
   *
   * <p>Confirms the {@code username != null} true branch still works correctly.</p>
   */
  @Test
  void equals_sameUsername_returnsTrue() {
    User user1 = new User("alice", "pw", "a@mail.com");
    User user2 = new User("alice", "pw", "b@mail.com");
    // Manually set same id so super.equals passes
    user1.setId(1);
    user2.setId(1);
    assertTrue(user1.equals(user2));
  }

  /**
   * Two User objects with the same id but different non-null usernames compare as unequal.
   *
   * <p>{@code super.equals()} passes (same id=5), then {@code username != null} is
   * true, but {@code equalsIgnoreCase("alice", "bob")} returns {@code false} —
   * covering the {@code &&} false-second branch at L121 that was previously
   * unexercised.</p>
   */
  @Test
  void equals_differentUsername_sameId_returnsFalse() {
    User user1 = new User("alice", "pw", "a@mail.com");
    User user2 = new User("bob", "pw", "b@mail.com");
    // Same id so super.equals() returns true, then equalsIgnoreCase() returns false
    user1.setId(5);
    user2.setId(5);
    assertFalse(user1.equals(user2));
  }
}
