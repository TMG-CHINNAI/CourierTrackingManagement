<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Register | Courier Tracking</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="auth-layout">
            <section class="auth-intro">
                <div class="brand">
                    <span class="brand-mark">CT</span> CourierTrack
                </div>
                <div class="intro-content">
                    <h1>Your parcels, connected.</h1>
                    <p>Create an account to view your shipments and follow their delivery progress.</p>
                </div>
                <p class="muted-light">Courier tracking portal</p>
            </section>
            <section class="auth-side">
                <div class="auth-card">
                    <h2>User registration</h2>
                    <p class="muted">Enter your name and contact details.</p>
                    <c:if test="${not empty error}">
                        <div class="notice error" role="alert">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/register" method="post">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <label for="fullname">Full name</label>
                        <input id="fullname" name="fullname" value="<c:out value='${param.fullname}'/>" maxlength="100" autocomplete="name" required>
                        <label for="email">Email address</label>
                        <input id="email" name="email" value="<c:out value='${param.email}'/>" type="email" maxlength="120" autocomplete="email" required>
                        <div class="form-grid">
                            <div>
                                <label for="contact">Contact number</label>
                                <input id="contact" name="contact" value="<c:out value='${param.contact}'/>" type="tel" pattern="[0-9]{10}" maxlength="10" required>
                            </div>
                        </div>
                        <label for="password">Password</label>
                        <input id="password" name="password" type="password" minlength="8" maxlength="128" autocomplete="new-password" required>
                        <p class="hint">Use at least 8 characters.</p>
                        <button class="btn-primary full" type="submit">Create account</button>
                    </form>
                    <p class="auth-link">Already registered? <a href="${pageContext.request.contextPath}/login.jsp">Sign in</a></p>
                </div>
            </section>
        </div>
    </body>
</html>
