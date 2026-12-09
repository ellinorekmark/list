package com.example.listig.lists.repositories;

import com.example.listig.TestcontainersConfiguration;
import com.example.listig.lists.ListRole;
import com.example.listig.lists.ListType;
import com.example.listig.lists.entities.UserList;
import com.example.listig.user.entities.LUser;
import com.example.listig.user.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@Transactional
class UserListRepositoryIntegrationTest {

    @Autowired
    private UserListRepository userListRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void nativePostgresQueriesWorkAgainstFlywaySchema() {
        LUser owner = createUser("owner", "owner@example.com");
        LUser editor = createUser("editor", "editor@example.com");

        UserList list = new UserList();
        list.setListName("Groceries");
        list.setType(ListType.BASIC);
        list.setListDesc("Weekly shopping");
        list.setCreatedAt(LocalDateTime.now());
        list.setLastEdited(LocalDateTime.now());
        list = userListRepository.saveAndFlush(list);

        userListRepository.upsertUserRoleInList(list.getId(), owner.getId(), ListRole.OWNER.toString());
        userListRepository.upsertUserRoleInList(list.getId(), editor.getId(), ListRole.VIEWER.toString());
        // Verify ON CONFLICT updates existing role rather than failing
        userListRepository.upsertUserRoleInList(list.getId(), editor.getId(), ListRole.EDITOR.toString());

        assertThat(userListRepository.findListsByUserId(owner.getId())).hasSize(1);
        assertThat(userListRepository.findListUserByListAndRole(list.getId(), "Owner")).containsExactly("owner");
        assertThat(userListRepository.findListUserByListAndRole(list.getId(), "Editor")).containsExactly("editor");
        assertThat(userListRepository.userOwnsList(owner.getId(), list.getId())).isEqualTo(list.getId());
        assertThat(userListRepository.userHasEditRights(editor.getId(), list.getId())).isEqualTo(list.getId());
        assertThat(userListRepository.countUsers(list.getId())).containsExactlyInAnyOrder(owner.getId(), editor.getId());

        List<Long> sharedLists = userListRepository.countSharedLists();
        assertThat(sharedLists).containsExactly(list.getId());
    }

    private LUser createUser(String username, String email) {
        LUser user = new LUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPwHash("hashed-password");
        user.setMemberSince(LocalDateTime.now());
        return userRepository.saveAndFlush(user);
    }
}
