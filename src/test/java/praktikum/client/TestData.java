package praktikum.client;

import praktikum.model.User;

import java.util.UUID;

public class TestData {

    public static User randomUser() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new User(
                "user_" + id + "@yandex.ru",
                "pass_" + id,
                "User " + id
        );
    }
}
