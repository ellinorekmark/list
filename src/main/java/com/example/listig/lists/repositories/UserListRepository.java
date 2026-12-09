package com.example.listig.lists.repositories;

import com.example.listig.lists.entities.UserList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserListRepository extends JpaRepository<UserList, Long> {
    UserList getUserListById(Long id);
    UserList getUserListByUuid(String uuid);

    @Query(value = "SELECT l.* FROM user_lists l JOIN list_users lu ON l.id = lu.list_id WHERE lu.user_id = :userId", nativeQuery = true)
    List<UserList> findListsByUserId(@Param("userId") Long userId);

    @Query(value = "SELECT u.username FROM users u JOIN list_users lu ON u.id = lu.user_id WHERE lu.list_id = :listId AND lu.list_role = :role", nativeQuery = true)
    List<String> findListUserByListAndRole(@Param("listId") Long listId, @Param("role") String role);

    @Modifying
    @Query(value = "INSERT INTO list_users (list_id, user_id, list_role) VALUES (:listId, :userId, :role) " +
            "ON CONFLICT (list_id, user_id) DO UPDATE SET list_role = EXCLUDED.list_role", nativeQuery = true)
    void upsertUserRoleInList(@Param("listId") Long listId, @Param("userId") Long userId, @Param("role") String role);

    @Query(value = "SELECT lu.list_id FROM user_lists l JOIN list_users lu ON l.id = lu.list_id WHERE lu.user_id = :userId AND lu.list_id = :listId AND lu.list_role = 'Owner'", nativeQuery = true)
    Long userOwnsList(@Param("userId") Long userId, @Param("listId") Long listId);

    @Modifying
    @Query(value = "DELETE FROM list_users WHERE list_id = :listId", nativeQuery = true)
    void deleteListsAndUsers(@Param("listId") Long listId);

    @Modifying
    @Query(value = "INSERT INTO list_users (list_id, user_id, list_role) VALUES (:listId, :listUser, :listRole)", nativeQuery = true)
    void addListUser(@Param("listId") Long listId, @Param("listUser") Long listUser, @Param("listRole") String listRole);

    @Query(value = "SELECT lu.list_id FROM user_lists l JOIN list_users lu ON l.id = lu.list_id WHERE lu.user_id = :userId AND lu.list_id = :listId AND lu.list_role IN ('Owner', 'Editor')", nativeQuery = true)
    Long userHasEditRights(@Param("userId") Long userId, @Param("listId") Long listId);

    @Modifying
    @Query(value = "DELETE FROM list_users WHERE list_id = :listId AND user_id = :user", nativeQuery = true)
    void removeListUser(@Param("listId") Long listId, @Param("user") Long user);

    @Query(value = "SELECT list_id FROM list_users GROUP BY list_id HAVING COUNT(DISTINCT user_id) > 1", nativeQuery = true)
    List<Long> countSharedLists();

    @Query(value = "SELECT user_id FROM list_users WHERE list_id = :id", nativeQuery = true)
    List<Long> countUsers(@Param("id") Long id);

    @Modifying
    @Query("UPDATE UserList e SET e.uuid = NULL WHERE e.id = :id")
    void setUuidToNullById(@Param("id") Long id);


}