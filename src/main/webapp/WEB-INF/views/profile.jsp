<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>My profile | Courier Tracking</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="layout">
            <%@ include file="sidebar.jspf" %>
            <main class="main-content">
                <header class="topbar">
                    <div>
                        <p class="eyebrow">Account</p>
                        <h1>My profile</h1>
                        <p class="muted">Your registered account details.</p>
                    </div>
                </header>
                <div class="content-card form-card">
                    <dl class="profile">
                        <div>
                            <dt>Full name</dt>
                            <dd><c:out value="${user.fullname}"/></dd>
                        </div>
                        <div>
                            <dt>Email address</dt>
                            <dd><c:out value="${user.email}"/></dd>
                        </div>
                        <div>
                            <dt>Contact number</dt>
                            <dd><c:out value="${user.contact}"/></dd>
                        </div>
                        <div>
                            <dt>Role</dt>
                            <dd><c:out value="${user.role}"/></dd>
                        </div>
                    </dl>
                </div>
            </main>
        </div>
    </body>
</html>
