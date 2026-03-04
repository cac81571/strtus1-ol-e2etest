package com.example.e2e;

import com.example.e2e.pages.TodoListPage;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.nio.file.Paths;

/**
 * Struts1 TODO アプリの E2E テスト（Playwright Java + JUnit 5 + Page Object Model）。
 * 実行前に docker compose up で http://localhost:9080 を起動しておくこと。
 */
public class TodoE2ETest {

    private static Playwright playwright;
    private static Browser browser;

    private static final String BASE_URL = "http://localhost:9080";

    @BeforeAll
    static void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(true));
    }

    @AfterAll
    static void teardown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    void canAddAndDeleteTodo() {
        try (BrowserContext context = browser.newContext();
             Page page = context.newPage()) {

            TodoListPage todoListPage = new TodoListPage(page, BASE_URL);

            todoListPage.navigate();
            Assertions.assertTrue(todoListPage.isListHeadingVisible());

            int beforeCount = todoListPage.getTodoRowCount();

            String title = "Playwright Java " + System.currentTimeMillis();
            todoListPage.addTodo(title);
            todoListPage.waitAfterAction();

            Assertions.assertTrue(todoListPage.isListHeadingVisible());
            Assertions.assertTrue(todoListPage.isTodoVisible(title));

            todoListPage.takeScreenshot(Paths.get("screenshots/todo-list.png"), true);

            int afterCount = todoListPage.getTodoRowCount();
            Assertions.assertTrue(afterCount >= beforeCount + 1);

            todoListPage.deleteTodoByTitle(title);
            todoListPage.waitAfterAction();

            Assertions.assertEquals(0, todoListPage.getTodoCountByTitle(title));

            todoListPage.takeScreenshot(Paths.get("screenshots/todo-list-after-delete.png"), true);
        }
    }
}
