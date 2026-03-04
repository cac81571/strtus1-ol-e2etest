package com.example.struts.action;

import com.example.struts.form.TodoForm;
import com.example.todo.TodoDAO;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * TODO を追加して一覧にリダイレクト。
 */
public class AddTodoAction extends Action {

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request, HttpServletResponse response) throws Exception {
        TodoForm todoForm = (TodoForm) form;
        String title = todoForm.getTitle();
        if (title != null && !title.trim().isEmpty()) {
            TodoDAO.insert(title);
        }
        return mapping.findForward("success");
    }
}
