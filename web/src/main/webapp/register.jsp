
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Register | National Bank</title>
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
            border-radius: 1.25rem;
            padding: 3rem 2rem;
            width: 100%;
            max-width: 500px;
            box-shadow: 0 12px 30px rgba(0, 0, 0, 0.2);
            animation: fadeIn 0.7s ease;
        }

        h3 {
            color: #ffffff;
            font-weight: 600;
        }

        .form-label,
        .text-muted,
        .text-light {
            color: #ffffff !important;
        }

        .glass-input {
            background: rgba(255, 255, 255, 0.25);
            border: 1px solid rgba(255, 255, 255, 0.4);
            color: #fff;
            backdrop-filter: blur(5px);
            border-radius: 10px;
        }

        .glass-input::placeholder {
            color: rgba(255, 255, 255, 0.7);
        }

        .glass-input:focus {
            background: rgba(255, 255, 255, 0.35);
            border-color: #ffffff;
            color: #fff;
            box-shadow: 0 0 0 0.2rem rgba(255, 255, 255, 0.4);
        }

        .text-white a {
            color: #fff;
            font-weight: 600;
        }

        .btn-warning{
            border-radius: 10px;
        }

        @keyframes fadeIn {
            from {opacity: 0; transform: translateY(20px);}
            to {opacity: 1; transform: translateY(0);}
        }

    </style>
</head>
<body>

<div class="auth-box">
    <h3 class="text-center mb-3 text-warning fw-bold">Create an Account</h3>
    <p class="text-center mb-4 text-light">Start managing your banking today with National Bank</p>

    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } %>

    <form method="POST" action="${pageContext.request.contextPath}/register">
        <div class="row mb-3">
            <div class="col-md-6">
                <label for="firstName" class="form-label">First Name</label>
                <input type="text" id="firstName" name="firstName" class="form-control glass-input" required placeholder="John">
            </div>
            <div class="col-md-6">
                <label for="lastName" class="form-label">Last Name</label>
                <input type="text" id="lastName" name="lastName" class="form-control glass-input" required placeholder="Doe">
            </div>
        </div>

        <div class="mb-3">
            <label for="mobile" class="form-label">Contact Number</label>
            <input type="tel" id="mobile" name="mobile" class="form-control glass-input" required placeholder="0751234567">
        </div>

        <div class="mb-3">
            <label for="email" class="form-label">Email Address</label>
            <input type="email" id="email" name="email" class="form-control glass-input" required placeholder="you@example.com">
        </div>

        <div class="mb-3">
            <label for="password" class="form-label">Password</label>
            <input type="password" id="password" name="password" class="form-control glass-input" required placeholder="Create a password">
        </div>

        <div class="mb-4">
            <label for="confirmPassword" class="form-label">Confirm Password</label>
            <input type="password" id="confirmPassword" name="confirmPassword" class="form-control glass-input" required placeholder="Re-enter password">
        </div>

        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Register</button>
        </div>

        <div class="text-center mt-3 text-white">
            <span>Already have an account?</span>
            <a href="index.jsp" class="text-decoration-none">Login</a>
        </div>
    </form>
</div>

</body>
</html>

