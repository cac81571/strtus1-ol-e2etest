package com.example.e2e.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.nio.file.Path;

/**
 * TODO 一覧画面の Page Object。
 * Struts1 TODO アプリのリスト・追加・削除の操作と状態取得をカプセル化する。
 */
public class TodoListPage {

    private final Page page;
    private final String baseUrl;

    public TodoListPage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;
    }

    /** 一覧画面に遷移する */
    public void navigate() {
        page.navigate(baseUrl + "/");
    }

    /** 「TODO リスト」見出しが表示されているか */
    public boolean isListHeadingVisible() {
        return page.getByText("TODO リスト").isVisible();
    }

    /** テーブル行数（TODO 件数） */
    public int getTodoRowCount() {
        return page.locator("table tbody tr").count();
    }

    /** 新規 TODO を追加する（タイトルを入力して「追加」ボタンをクリック） */
    public void addTodo(String title) {
        page.fill("#title", title);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("追加")).click();
    }

    /** 指定タイトルの TODO が表示されているか */
    public boolean isTodoVisible(String title) {
        return page.getByText(title).isVisible();
    }

    /** 指定タイトルの TODO の表示件数（削除後の 0 確認用） */
    public int getTodoCountByTitle(String title) {
        return page.getByText(title).count();
    }

    /** 指定タイトルの TODO の行にある「削除」をクリックする */
    public void deleteTodoByTitle(String title) {
        page.locator("table tbody tr")
                .filter(new Locator.FilterOptions().setHasText(title))
                .first()
                .getByText("削除")
                .click();
    }

    /** 操作後の安定化用に短く待機（POST リダイレクトなど） */
    public void waitAfterAction() {
        page.waitForTimeout(500);
    }

    /** 画面のスクリーンショットを保存する */
    public void takeScreenshot(Path path, boolean fullPage) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(path)
                .setFullPage(fullPage));
    }
}
