<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Login | Courier Tracking</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <div class="auth-layout">
            <section class="auth-intro">
                <div class="brand">
                    <span class="brand-mark">CT</span> CourierTrack
                </div>
                <div class="intro-content">
                    <h1>Every parcel. Every milestone.</h1>
                    <p>Create shipments, update delivery progress and follow every parcel from booking to delivery.</p>
                    <div class="intro-steps">
                        <span>Track parcels</span><span>View updates</span><span>Follow delivery</span>
                    </div>
                </div>
                <p class="muted-light">Courier tracking portal</p>
            </section>
            <section class="auth-side">
                <div class="auth-card">
                    <h2>Welcome back</h2>
                    <p class="muted">Sign in to your user or administrator account.</p>
                    <c:if test="${not empty error}">
                        <div class="notice error" role="alert">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>
                    <c:if test="${param.registered eq '1'}">
                        <div class="notice success">
                            Registration successful. Please sign in.
                        </div>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/login" method="post">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <label for="email">Email address</label>
                        <input id="email" name="email" type="email" autocomplete="email" maxlength="120" placeholder="you@example.com" required>
                        <label for="password">Password</label>
                        <input id="password" name="password" type="password" autocomplete="current-password" maxlength="128" placeholder="Enter your password" required>
                        <button class="btn-primary full" type="submit">Sign in</button>
                    </form>
                    <p class="auth-link">New user? <a href="${pageContext.request.contextPath}/register.jsp">Create an account</a></p>
                </div>
            </section>
        </div>
    </body>
</html>
