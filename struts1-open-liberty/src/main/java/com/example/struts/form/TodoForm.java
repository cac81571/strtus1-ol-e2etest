package com.example.struts.form;

import org.apache.struts.action.ActionForm;

import javax.servlet.http.HttpServletRequest;

/**
 * TODO 追加用の ActionForm。
 */
public class TodoForm extends ActionForm {

    private static final long serialVersionUID = 1L;

    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public void reset(org.apache.struts.action.ActionMapping mapping, HttpServletRequest request) {
        super.reset(mapping, request);
        title = null;
    }
}
