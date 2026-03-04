package com.example.struts.action;

import com.example.todo.Todo;
import com.example.todo.TodoDAO;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * TODO 一覧表示。
 */
public class ListTodoAction extends Action {

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Todo> list = TodoDAO.findAll();
        request.setAttribute("todoList", list);
        return mapping.findForward("success");
    }
}
