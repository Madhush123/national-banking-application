<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="lk.cleox.bank.app.core.model.Account" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
    if (userOpt == null || !userOpt.isPresent()) {
        response.sendRedirect("index.jsp");
        return;
    }

    User user = userOpt.get();

%>

<div class="container">

    <div class="glass-card mb-4">
        <h2 class="text-warning fw-bold">Welcome to Your Dashboard</h2>
        <p>This is your secure digital banking space. Use the navigation panel to get started.</p>
    </div>

    <div class="row">
        <%
            for (Account acc : user.getAccounts()) {
        %>
        <div class="col-md-4 mb-4">
            <div class="glass-card text-center">
                <h5 class="text-warning fw-bold mb-3">Account #<%= acc.getAccountNo()%></h5>
                <p><strong><%= acc.getType() %></strong></p>
                <p><strong>LKR <%= String.format("%.2f", acc.getBalance()) %> </strong></p>
                <p style="color: <%= String.valueOf(acc.getStatus()).equals("ACTIVE") ? "#006400" : "#8b0000" %>;">
                    <strong><%= acc.getStatus() %></strong>
                </p>
            </div>
        </div>

        <% }
            %>
    </div>

    <div class="row">

</div>
</div>
