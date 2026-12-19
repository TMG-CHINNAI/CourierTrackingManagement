<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Users | Courier Tracking</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="layout">
            <%@ include file="sidebar.jspf" %>
            <main class="main-content">
                <header class="topbar">
                    <div>
                        <p class="eyebrow">Administration</p>
                        <h1>Registered users</h1>
                        <p class="muted">View registered user names and contact details.</p>
                    </div>
                </header>
                <div class="content-card table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Full name</th>
                                
                                <th>Email</th>
                                <th>Contact</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${users}" var="r">
                                <tr>
                                    <td>${r.id}</td>
                                    <td><c:out value="${r.fullname}"/></td>
                                    
                                    <td><c:out value="${r.email}"/></td>
                                    <td><c:out value="${r.contact}"/></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty users}">
                                <tr>
                                    <td colspan="4">No users registered yet.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </main>
        </div>
    </body>
</html>
