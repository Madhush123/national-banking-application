<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="lk.cleox.bank.app.core.model.Account" %>
<%@ page import="java.util.Optional" %>
<%@ page import="java.util.List" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
    List<User> users= (List<User>) application.getAttribute("users");
    List<Account> accounts= (List<Account>) application.getAttribute("accounts");

    if (userOpt == null || !userOpt.isPresent()) {
        response.sendRedirect("index.jsp");
        return;
    }

%>

<div class="container">

    <div class="glass-card mb-4">
        <h2 class="text-warning fw-bold">Welcome to the Admin Dashboard</h2>
        <p>Manage users, accounts, and system settings securely.</p>
    </div>

    <div class="row">

        <div class="col-md-6 mb-4">
            <div class="glass-card text-center">
                <h5 class="text-warning fw-bold mb-3">All Users</h5>
                <h1><%= users.size()%></h1>
            </div>

        </div>

        <div class="col-md-6 mb-4">
            <div class="glass-card text-center">
                <h5 class="text-warning fw-bold mb-3">All Accounts</h5>
                <h1><%= accounts.size()%></h1>
            </div>

        </div>

    </div>

    <div class="row">

    </div>
</div>
