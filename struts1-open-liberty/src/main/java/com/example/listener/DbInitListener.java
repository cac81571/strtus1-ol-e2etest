package com.example.listener;

import com.example.todo.TodoDAO;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * アプリ起動時に H2 (Oracle モード) の TODO テーブルを初期化する。
 */
public class DbInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            TodoDAO.initSchema();
        } catch (Exception e) {
            throw new RuntimeException("Failed to init TODO schema", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
