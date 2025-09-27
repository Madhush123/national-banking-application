<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="lk.cleox.bank.app.core.model.Account" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
  Optional<User> userOpt = (Optional<User>) session.getAttribute("user");
  if (userOpt == null || !userOpt.isPresent()) {
    response.sendRedirect("index.jsp");
    return;
  }
  User user = userOpt.get();
%>

<div class="glass-card p-4">
  <h3 class="mb-4 text-warning fw-bold">Transaction History</h3>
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
    <label for="accountSelect" class="form-label">Select Account:</label>
    <select id="accountSelect" class="form-select" required>
      <option value="" disabled selected>Choose your account</option>
      <% for (Account acc : user.getAccounts()) { %>
      <option value="<%= acc.getAccountNo() %>"><%= acc.getAccountNo() %></option>
      <% } %>
    </select>
  </div>

  <div id="balanceDisplay" class="mb-3" style="font-weight:bold; font-size:1.2rem;">
    Select an account to view balance
  </div>

  <table class="table table-striped table-bordered">
    <thead class="table-dark">
    <tr>
      <th>Date</th>
      <th>From/To Account</th>
      <th>Amount</th>
      <th>Description</th>
      <th>Status</th>
      <th>Action</th>
    </tr>
    </thead>
    <tbody id="transactionTableBody">
    <tr><td colspan="7" class="text-center">Select an account to view transactions</td></tr>
    </tbody>
  </table>
</div>

<script>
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
              document.getElementById("transactionTableBody").innerHTML = data.transactionsHtml || "<tr><td colspan='7' class='text-center'>No transactions found</td></tr>";
            })
            .catch(err => {
              document.getElementById("balanceDisplay").innerText = "Error loading transactions";
              document.getElementById("transactionTableBody").innerHTML = "<tr><td colspan='7' class='text-center'>Error loading transactions</td></tr>";
              console.error(err);
            });
  });
</script>
