<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="lk.cleox.bank.app.core.model.Account" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%
    Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
    if (userOpt == null || !userOpt.isPresent()) {
        response.sendRedirect("index.jsp");
        return;
    }
    User user = userOpt.get();

%>


<div class="glass-card">
    <h3 class="mb-1 text-warning fw-bold">Make a Transaction</h3>
    <p class="text-light mb-4">Transfer funds to another account instantly or schedule a future payment.</p>

    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        <%= request.getParameter("success") %>
    </div>
    <% } %>

    <form method="POST" action="${pageContext.request.contextPath}/user/makeTransaction" id="transactionForm">
        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">From Account Number</label>
                <select name="fromAccount" class="form-select glass-input text-dark" id="fromAccountSelect" required>
                    <option value="" disabled selected>Select your account</option>
                    <%
                        for (Account acc : user.getAccounts()) {
                    %>
                    <option value="<%= acc.getAccountNo() %>">
                        <%= acc.getAccountNo() %>
                    </option>
                    <%
                        }
                    %>
                </select>
                <small class="text-light fst-italic">Your linked bank account number</small>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Amount (LKR)</label>
                <input type="number" name="amount" min="1" class="form-control glass-input" required placeholder="Eg: 5000">
                <small class="text-light fst-italic">Minimum amount: LKR 10</small>
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">To Account Number</label>
                <input type="text" name="toAccount" class="form-control glass-input" required placeholder="Eg: 10067543" id="toAccountInput">
                <small class="text-light fst-italic">Recipient's National Bank account number</small>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Recipient Name</label>
                <input type="text" class="form-control glass-input" id="recipientName" readonly placeholder="Recipient will appear here">
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Transfer Type</label>
                <select name="transferType" class="form-select glass-input text-dark" required>
                    <option value="" disabled selected>Select transfer type</option>
                    <option value="IMMEDIATE">Immediate</option>
                    <option value="SCHEDULED">Scheduled</option>
                </select>
                <small class="text-light fst-italic">Scheduled allows you to choose a date</small>
            </div>
            <div class="col-md-6" id="scheduledDateDiv" style="display: none;">
                <label class="form-label text-white">Schedule Date</label>
                <input type="date" name="scheduleDate" class="form-control glass-input">
                <small class="text-light fst-italic">Choose a future date</small>
            </div>
        </div>

        <div class="mb-3">
            <label class="form-label text-white">Description (Optional)</label>
            <textarea name="remarks" class="form-control glass-input" rows="2" placeholder="Add a note for reference"></textarea>
        </div>

        <input type="hidden" name="option"  value="otp">

        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Send Money</button>
        </div>
    </form>
</div>


<script>

    document.querySelector('select[name="transferType"]').addEventListener('change', function () {
        const scheduleDiv = document.getElementById("scheduledDateDiv");
        if (this.value === "SCHEDULED") {
            scheduleDiv.style.display = "block";
        } else {
            scheduleDiv.style.display = "none";
        }
    });

    const balanceMap = {
        <% for (Account acc : user.getAccounts()) { %>
        "<%= acc.getAccountNo() %>": "<%= acc.getBalance() %>",
        <% } %>
    };

    document.getElementById("fromAccountSelect").addEventListener("change", function () {
        const selected = this.value;
        const balance = balanceMap[selected] || 0;
        document.getElementById("accountBalance").value = "LKR " + Number(balance).toLocaleString();
    });


    document.getElementById("toAccountInput").addEventListener("blur", function () {
        const toAccount = this.value.trim();
        if (toAccount.length >= 4) {
            fetch('${pageContext.request.contextPath}/user/findUserByAccount?accountNo=' + toAccount)
                .then(res => res.json())
                .then(data => {
                    if (data.success) {
                        document.getElementById("recipientName").value = data.accountHolderName;
                    } else {
                        document.getElementById("recipientName").value = "Account not found";
                    }
                })
                .catch(() => {
                    document.getElementById("recipientName").value = "Error fetching name";
                });
        } else {
            document.getElementById("recipientName").value = "";
        }
    });

</script>

