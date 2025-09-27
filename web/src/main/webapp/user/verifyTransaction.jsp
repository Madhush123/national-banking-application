<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="java.util.Optional" %>
<%@ page import="lk.cleox.bank.app.core.model.TransactionInfo" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

        <%
            Optional<User> userOpt = (Optional<User>) session.getAttribute("user");
            TransactionInfo transactionInfo=(TransactionInfo) request.getSession().getAttribute("transactionInfo");
            if (userOpt == null || !userOpt.isPresent()) {
                response.sendRedirect("index.jsp");
                return;
            }

            request.setAttribute("user", userOpt.get());
            request.setAttribute("transactionInfo",transactionInfo);

        %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Verify | National Bank</title>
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

        h3, .form-label, .text-light {
            color: #ffffff !important;
        }

        .code-input {
            width: 60px;
            height: 60px;
            margin: 0 8px;
            font-size: 28px;
            text-align: center;
            background: rgba(255, 255, 255, 0.25);
            border: 1px solid rgba(255, 255, 255, 0.4);
            color: white;
            border-radius: 8px;
            outline: none;
            backdrop-filter: blur(5px);
        }

        .code-input:focus {
            border-color: white;
            background: rgba(255, 255, 255, 0.4);
            box-shadow: 0 0 0 0.2rem rgba(255, 255, 255, 0.4);
        }

        .btn-light {
            background-color: #ffffff;
            color: #2575fc;
            font-weight: 600;
            border: none;
            border-radius: 10px;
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
    <h3 class="text-center mb-3 text-warning fw-bold">Transaction Confirmation</h3>
    <p class="text-center mb-4 text-light">Enter the 4-digit code sent to your email</p>


    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        <%= request.getParameter("success") %>
    </div>
    <% } %>

    <form method="POST" action="${pageContext.request.contextPath}/user/makeTransaction" id="verifyForm">
        <div class="d-flex justify-content-center mb-4">
            <input type="text" maxlength="1" name="code1" class="code-input" required>
            <input type="text" maxlength="1" name="code2" class="code-input" required>
            <input type="text" maxlength="1" name="code3" class="code-input" required>
            <input type="text" maxlength="1" name="code4" class="code-input" required>
        </div>

        <input type="hidden" name="option"  value="confirm">

        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Confirm</button>
        </div>


    </form>
</div>

<script>

    const inputs = document.querySelectorAll('.code-input');
    inputs.forEach((input, index) => {
        input.addEventListener('input', () => {
            if (input.value.length === 1 && index < inputs.length - 1) {
                inputs[index + 1].focus();
            }
        });

        input.addEventListener('keydown', (e) => {
            if (e.key === 'Backspace' && !input.value && index > 0) {
                inputs[index - 1].focus();
            }
        });
    });

    document.getElementById("verifyForm").addEventListener("submit", function (e) {
        const code = Array.from(inputs).map(input => input.value).join("");
        const hidden = document.createElement("input");
        hidden.type = "hidden";
        hidden.name = "code";
        hidden.value = code;
        this.appendChild(hidden);
    });
</script>

</body>
</html>

