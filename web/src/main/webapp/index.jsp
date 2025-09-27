<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login | National Bank</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600&display=swap" rel="stylesheet">

    <style>
        body {
            font-family: 'Inter', sans-serif;
            height: 100vh;
            margin: 0;
            background: linear-gradient(to right, #6a11cb, #2575fc);
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .auth-box {
            background: rgba(255, 255, 255, 0.15);
            backdrop-filter: blur(20px);
            -webkit-backdrop-filter: blur(20px);
            border: 1px solid rgba(255, 255, 255, 0.3);
            padding: 3rem 2.5rem;
            border-radius: 1.25rem;
            box-shadow: 0 12px 30px rgba(0, 0, 0, 0.2);
            width: 100%;
            max-width: 500px;
            animation: fadeIn 0.7s ease;
        }


        h3 {
            color: #2575fc;
            font-weight: 600;
        }

        .glass-input {
            background: rgba(255, 255, 255, 0.25);
            border: 1px solid rgba(255, 255, 255, 0.4);
            color: #fff;
            backdrop-filter: blur(5px);
            -webkit-backdrop-filter: blur(5px);
            border-radius: 10px;
        }

        .glass-input::placeholder {
            color: rgba(255, 255, 255, 0.7);
        }

        .glass-input:focus {
            background: rgba(255, 255, 255, 0.35);
            box-shadow: 0 0 0 0.2rem rgba(255, 255, 255, 0.4);
            border-color: #ffffff;
            color: #fff;
        }


        .form-control:focus {
            box-shadow: 0 0 0 0.2rem rgba(37,117,252,0.25);
            border-color: #2575fc;
        }

        .btn-warning{
            border-radius: 10px;
        }



        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }
    </style>
</head>
<body>

<div class="auth-box">
    <h3 class="text-center mb-1 text-warning fw-bold">Welcome to National Bank</h3>
    <p class="text-center mb-4 text-light">Secure Login to Your Digital Banking</p>

    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        <%= request.getParameter("success") %>
    </div>
    <% } %>


    <form method="POST" action="${pageContext.request.contextPath}/login">
        <div class="mb-3">
            <label for="email" class="form-label text-light">Email</label>
            <input type="text" id="email" name="email" class="form-control glass-input" required placeholder="Enter email address">
        </div>

        <div class="mb-4">
            <label for="password" class="form-label text-light">Password</label>
            <input type="password" id="password" name="password" class="form-control glass-input" required placeholder="Enter password">
        </div>

        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Login</button>
        </div>

        <div class="text-center mt-3">
            <span class="text-light">Don't have an account?</span>
            <a href="register.jsp" class="text-white fw-bold text-decoration-none">Register</a>
        </div>
    </form>

</div>

</body>
</html>

