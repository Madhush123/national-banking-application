<%@ page import="java.util.Optional" %>
<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="lk.cleox.bank.app.core.model.Account" %>
<%@ page import="java.util.List" %>
<%@ page import="lk.cleox.bank.app.core.model.UserType" %>
<%@ page import="lk.cleox.bank.app.core.model.MonthlyInterest" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page session="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<%

    Optional<User> user = (Optional<User>) request.getSession().getAttribute("user");
    if (user == null) {
        response.sendRedirect("index.jsp");
        return;
    }
    request.setAttribute("user", user.get());

%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dashboard | National Bank</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600&display=swap" rel="stylesheet">

    <style>
        body {
            margin: 0;
            padding: 0;
            font-family: 'Inter', sans-serif;
            height: 100vh;
            background: linear-gradient(to right, #6a11cb, #2575fc);
            overflow: hidden;
        }

        .navbar {
            background: rgba(255, 255, 255, 0.15);
            backdrop-filter: blur(15px);
            border-bottom: 1px solid rgba(255, 255, 255, 0.2);
            color: white;
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            height: 56px;
        }

        .navbar-brand {
            font-weight: 600;
            color: #ffffff;
        }


        .btn-logout {
            background: rgba(255, 255, 255, 0.2);
            color: white;
            border: none;
        }

        .btn-logout:hover {
            background: rgba(255, 255, 255, 0.3);
        }

        .dashboard-container {
            display: flex;
            margin-top: 56px;
            margin-bottom: 60px;
            height: calc(100vh - 56px - 60px);
        }

        .sidebar {
            width: 250px;
            overflow-y: auto;
            background-color: rgba(0, 0, 0, 0.2);
            backdrop-filter: blur(10px);
            color: white;
            padding: 1rem;
        }

        .sidebar a {
            display: block;
            padding: 14px 24px;
            color: white;
            font-weight: 500;
            text-decoration: none;
            transition: all 0.3s ease;
        }

        .sidebar a:hover,
        .sidebar a.active {
            background: rgba(255, 255, 255, 0.2);
            border-left: 4px solid #00d4ff;
        }

        .content {

            flex: 1;
            overflow-y: auto;
            padding: 2rem;
            background: rgba(255, 255, 255, 0.1);
            backdrop-filter: blur(20px);
            color: white;

        }

        .glass-card {
            background: rgba(255, 255, 255, 0.1);
            border: 1px solid rgba(255, 255, 255, 0.2);
            border-radius: 1rem;
            padding: 2rem;
            color: white;
            box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15);
            animation: fadeIn 0.8s ease;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }

        ::-webkit-scrollbar {
            width: 8px;
        }

        ::-webkit-scrollbar-thumb {
            background-color: rgba(255, 255, 255, 0.3);
            border-radius: 10px;
        }

        .glass-footer {
            background: rgba(255, 255, 255, 0.1);
            border-top: 1px solid rgba(255, 255, 255, 0.2);
            backdrop-filter: blur(10px);
            box-shadow: 0 -4px 10px rgba(0, 0, 0, 0.1);
            position: fixed;
            bottom: 0;
            left: 0;
            right: 0;
            height: 60px;
            z-index: 1000;
        }

        footer a {
            color: #ffffffcc;
            text-decoration: none;
        }

        footer a:hover {
            color: #ffffff;
            text-decoration: underline;
        }


    </style>
</head>
<body>

<%
if(user.get().getUserType().equals(UserType.USER)){
    %>
<nav class="navbar navbar-expand-lg px-4 py-2">
    <div class="container-fluid">
        <span class="navbar-brand">National Bank</span>
        <div class="ms-auto d-flex align-items-center gap-3">
            <span class="text-white">Welcome, <strong><%=user.get().getLastName()%></strong></span>
            <form method="post" action="${pageContext.request.contextPath}/logout">
                <button class="btn btn-logout btn-sm">Logout</button>
            </form>
        </div>
    </div>
</nav>

<div class="dashboard-container">
    <div class="sidebar">
        <a href="dashboard.jsp?content=userDashboard" class="${param.content eq 'userDashboard' ? 'active' : ''}">Dashboard</a>
        <a href="dashboard.jsp?content=createAccount" class="${param.content eq 'createAccount' ? 'active' : ''}">Create Bank Account</a>
        <a href="dashboard.jsp?content=makeTransaction" class="${param.content eq 'makeTransaction' ? 'active' : ''}">Make Transactions</a>
        <a href="dashboard.jsp?content=transactionHistory" class="${param.content eq 'transactionHistory' ? 'active' : ''}">Transaction History</a>
        <a href="dashboard.jsp?content=profile" class="${param.content eq 'profile' ? 'active' : ''}">My Profile</a>
    </div>

    <div class="content">

        <c:choose>
            <c:when test="${not empty param.content}">
                <jsp:include page="user/${param.content}.jsp" />
            </c:when>
            <c:otherwise>
                <jsp:include page="user/userDashboard.jsp" />
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%
}

else{

    List<User> users= (List<User>) application.getAttribute("users");
    application.setAttribute("users",users);

    List<Account> accounts= (List<Account>) application.getAttribute("accounts");
    application.setAttribute("accounts",accounts);

    MonthlyInterest interest= (MonthlyInterest) request.getSession().getAttribute("interest");
    request.setAttribute("interest",interest);


%>
<nav class="navbar navbar-expand-lg px-4 py-2">
    <div class="container-fluid">
        <span class="navbar-brand">National Bank Admin Panel</span>
        <div class="ms-auto d-flex align-items-center gap-3">
            <span class="text-white">Admin: <strong><%=user.get().getLastName()%></strong></span>
            <form method="post" action="${pageContext.request.contextPath}/logout">
                <button class="btn btn-logout btn-sm">Logout</button>
            </form>
        </div>
    </div>
</nav>

<div class="dashboard-container">
    <div class="sidebar">
        <a href="dashboard.jsp?content=adminDashboard" class="${param.content eq 'adminDashboard' ? 'active' : ''}">Dashboard</a>
        <a href="dashboard.jsp?content=usersAndAccounts" class="${param.content eq 'usersAndAccounts' ? 'active' : ''}">Manage Users & Accounts</a>
        <a href="dashboard.jsp?content=manageInterest" class="${param.content eq 'scheduleInterest' ? 'active' : ''}">Manage Monthly Interest</a>
        <a href="dashboard.jsp?content=profile" class="${param.content eq 'profile' ? 'active' : ''}">Admin Profile</a>
    </div>

    <div class="content">
        <c:choose>
            <c:when test="${not empty param.content}">
                <jsp:include page="admin/${param.content}.jsp" />
            </c:when>
            <c:otherwise>
                <jsp:include page="admin/adminDashboard.jsp" />
            </c:otherwise>
        </c:choose>
    </div>
</div>
<%
}
%>
<footer class="glass-footer text-center text-white mt-auto py-3">
    <div class="container">
        <p>
            &copy; 2025 <strong>National Bank</strong>. All Rights Reserved.
        </p>
    </div>
</footer>
</body>

</html>