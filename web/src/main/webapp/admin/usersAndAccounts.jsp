
<%@ page import="java.util.List" %>
<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%
    Optional<User> userOpt = (Optional<User>) session.getAttribute("user");
    List<User> users= (List<User>) application.getAttribute("users");
    if (userOpt == null || !userOpt.isPresent()) {
        response.sendRedirect("index.jsp");
        return;
    }
%>

<div class="glass-card p-4">
    <h3 class="fw-bold text-warning mb-4">Users & Accounts Management</h3>

    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        <%= request.getParameter("success") %>
    </div>
    <% } %>

    <div class="mb-3">
        <label for="userSelect" class="form-label">Select User:</label>
        <select id="userSelect" class="form-select" required>
            <option value="" disabled selected>Select a user</option>
            <% for (User sUser : users) { %>
            <option value="<%=sUser.getUserId()%>"><%=sUser.getFirstName()%> <%=sUser.getLastName()%></option>
            <% } %>
        </select>
    </div>

    <div id="profileInfo" class="mb-3 glass-card">
        <p class="text-white fw-bold">Name:<span id="profileName" class="text-dark"></span></p>
        <p class="text-white fw-bold">Email Address:<span id="profileEmail" class="text-dark"></span></p>
        <p class="text-white fw-bold">Mobile Number:<span id="profileMobile" class="text-dark"></span></p>
        <p class="text-white fw-bold">NIC Number:<span id="profileNIC" class="text-dark"></span></p>
        <p class="text-white fw-bold">Address:<span id="profileAddress" class="text-dark"></span></p>
        <p class="text-white fw-bold">City:<span id="profileCity" class="text-dark"></span></p>
        <p class="text-white fw-bold">Postal Code:<span id="profilePostalCode" class="text-dark"></span></p>

        <div class="d-flex align-items-center gap-2">
            <span class="text-white fw-bold">Status:</span>
            <form method="POST" action="${pageContext.request.contextPath}/admin/manageUsers" id="userStatusForm"><input type="hidden" name="email" id="userStatusInput"></form>
        </div>

    </div>

    <div class="mb-3">
        <label for="accountSelect" class="form-label">Select Account:</label>
        <select id="accountSelect" class="form-select" required>
            <option value="" selected disabled>Select a user first</option>
        </select>
    </div>


    <div class="d-flex align-items-center justify-content-between flex-wrap gap-3 mb-3">
        <h3 id="balanceDisplay" class="mb-0 fw-bold" style="font-size:1.2rem;">
            Select an account to view details
        </h3>
        <form method="POST" action="${pageContext.request.contextPath}/admin/manageAccounts"
              id="accountStatusForm" class="m-0 d-flex align-items-center">
            <input type="hidden" name="accountNo" id="accountStatusInput">

        </form>
    </div>

    <table class="table table-striped table-bordered">
        <thead class="table-dark">
        <tr>
            <th>Date</th>
            <th>From/To Account</th>
            <th>Amount</th>
            <th>Description</th>
            <th>Status</th>
        </tr>
        </thead>
        <tbody id="transactionTableBody">
        <tr><td colspan="7" class="text-center">Select an account to view transactions</td></tr>
        </tbody>
    </table>
</div>

<script>
    document.getElementById("userSelect").addEventListener("change", function () {
        const userId = this.value;
        fetch(`${pageContext.request.contextPath}/admin/userDetails?userId=` + userId)
            .then(res => res.json())
            .then(data => {
                if (!data.success) {
                    const profileInfo = document.getElementById("profileInfo");
                    const oldError = document.getElementById("userErrorMessage");
                    if (oldError) oldError.remove();
                    const errorMessage = document.createElement("p");
                    errorMessage.id = "userErrorMessage";
                    errorMessage.className = "text-danger fw-bold ";
                    errorMessage.innerText = "Error: " + data.message;
                    profileInfo.prepend(errorMessage);
                    return;
                }
                    document.getElementById("profileName").innerText =" "+ data.name;
                    document.getElementById("profileEmail").innerText =" "+ data.email;
                    document.getElementById("profileMobile").innerText =" "+ data.mobile;
                    document.getElementById("profileNIC").innerText =" "+ data.nic;
                    document.getElementById("profileAddress").innerText =" "+ data.address;
                    document.getElementById("profileCity").innerText =" "+ data.city;
                    document.getElementById("profilePostalCode").innerText =" "+ data.postalCode;
                    document.getElementById("accountSelect").innerHTML =" "+ data.accountsHtml;
                    document.getElementById("balanceDisplay").innerText = "Select an account to view balance";
                    document.getElementById("transactionTableBody").innerHTML ="<tr><td colspan='7' class='text-center'>Select an account to view transactions</td></tr>";

                const userStatusForm = document.getElementById("userStatusForm");
                const userStatusInput = document.getElementById("userStatusInput");
                userStatusInput.value = data.email;

                let oldUserStatusButton = document.getElementById("UserStatusButton");
                if (oldUserStatusButton) oldUserStatusButton.remove();

                let UserStatusButton = document.createElement("button");
                UserStatusButton.id = "UserStatusButton";
                UserStatusButton.type = "submit";
                UserStatusButton.className = data.status === "ACTIVE"
                    ? "btn btn-success text-white fw-bold btn-sm"
                    : "btn btn-danger text-white fw-bold btn-sm";
                UserStatusButton.innerText = data.status === "ACTIVE" ? "Active" : "Inactive";

                userStatusForm.appendChild(UserStatusButton);

                let oldAccountStatusButton = document.getElementById("accountStatusButton");
                if (oldAccountStatusButton) oldAccountStatusButton.remove();

            }).catch(err => {
            const profileInfo = document.getElementById("profileInfo");
            const errorMessage = document.createElement("p");
            errorMessage.id = "userErrorMessage";
            errorMessage.className = "text-danger fw-bold";
            errorMessage.innerText = "Error loading Users";
            profileInfo.prepend(errorMessage);
            console.error(err);
        })
    });

    document.getElementById("accountSelect").addEventListener("change", function () {
        const accountNo = this.value;
        if (!accountNo) {
            document.getElementById("balanceDisplay").innerText = "Select an account to view balance";
            document.getElementById("transactionTableBody").innerHTML = "<tr><td colspan='7' class='text-center'>Select an account to view transactions</td></tr>";
            return;
        }

        fetch('${pageContext.request.contextPath}/transactionHistory?accountNo='+accountNo)
            .then(response => response.json())
            .then(data => {
                if (!data.success) {
                    document.getElementById("balanceDisplay").innerText = "Error: " + data.message;
                    document.getElementById("transactionTableBody").innerHTML = "<tr><td colspan='7' class='text-center'>No transactions found</td></tr>";
                    return;
                }

                document.getElementById("balanceDisplay").innerText = "Current Balance: LKR "+data.balance;

                const accountStatusForm = document.getElementById("accountStatusForm");
                const accountStatusInput = document.getElementById("accountStatusInput");
                accountStatusInput.value = accountNo;

                let oldAccountStatusButton = document.getElementById("accountStatusButton");
                if (oldAccountStatusButton) oldAccountStatusButton.remove();

                let accountStatusButton = document.createElement("button");
                accountStatusButton.id = "accountStatusButton";
                accountStatusButton.type = "submit";
                accountStatusButton.className = data.status === "ACTIVE"
                    ? "btn btn-success text-white fw-bold btn-sm"
                    : "btn btn-danger text-white fw-bold btn-sm";
                accountStatusButton.innerText = data.status === "ACTIVE" ? "Active" : "Inactive";

                accountStatusForm.appendChild(accountStatusButton);

                document.getElementById("transactionTableBody").innerHTML = data.transactionsHtml || "<tr><td colspan='7' class='text-center'>No transactions found</td></tr>";
            })
            .catch(err => {
                document.getElementById("balanceDisplay").innerText = "Error loading transactions";
                document.getElementById("transactionTableBody").innerHTML = "<tr><td colspan='7' class='text-center'>Error loading transactions</td></tr>";
                console.error(err);
            });
    });


</script>
