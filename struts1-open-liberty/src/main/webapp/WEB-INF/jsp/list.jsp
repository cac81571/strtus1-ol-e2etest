<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://struts.apache.org/tags-html" prefix="html" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>TODO アプリ - Struts 1 + H2</title>
    <style>
        body { font-family: sans-serif; margin: 2rem; background: #f0f4f8; }
        .container { max-width: 560px; margin: 0 auto; }
        h1 { color: #1a365d; margin-top: 0; }
        .card { background: #fff; padding: 1.5rem; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); margin-bottom: 1rem; }
        .add-form { display: flex; gap: 8px; margin-bottom: 1rem; }
        .add-form input[type="text"] { flex: 1; padding: 10px; border: 1px solid #cbd5e0; border-radius: 6px; }
        .add-form input[type="submit"] { background: #3182ce; color: #fff; border: none; padding: 10px 20px; border-radius: 6px; cursor: pointer; }
        .add-form input[type="submit"]:hover { background: #2c5282; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 10px; text-align: left; border-bottom: 1px solid #e2e8f0; }
        th { background: #edf2f7; color: #2d3748; }
        .done { text-decoration: line-through; color: #718096; }
        .btn-del { background: #e53e3e; color: #fff; border: none; padding: 4px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; text-decoration: none; display: inline-block; }
        .btn-del:hover { background: #c53030; }
        .empty { color: #718096; padding: 1rem 0; }
        .db-info { font-size: 12px; color: #718096; margin-top: 1rem; }
    </style>
</head>
<body>
    <div class="container">
        <div class="card">
            <h1>TODO リスト</h1>
            <p class="db-info">H2 Database (Oracle モード) + Struts 1</p>

            <html:form action="/add" method="post">
                <div class="add-form">
                    <html:text property="title" size="40" maxlength="500" styleId="title"/>
                    <html:submit value="追加"/>
                </div>
            </html:form>

            <c:choose>
                <c:when test="${empty todoList}">
                    <p class="empty">TODO はまだありません。上から追加してください。</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>内容</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="todo" items="${todoList}">
                                <tr>
                                    <td><c:out value="${todo.id}"/></td>
                                    <td class="${todo.done ? 'done' : ''}"><c:out value="${todo.title}"/></td>
                                    <td>
                                        <a href="<c:url value='/delete.do'><c:param name='id' value='${todo.id}'/></c:url>" class="btn-del">削除</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</body>
</html>
