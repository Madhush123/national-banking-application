<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="java.util.Optional" %>
<%@ page import="lk.cleox.bank.app.core.model.MonthlyInterest" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%

    Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
    MonthlyInterest interest= (MonthlyInterest) request.getSession().getAttribute("interest");
    double monthlyInterest=interest.getInterest();

    if (userOpt == null|| !userOpt.isPresent()) {
        response.sendRedirect("index.jsp");
        return;
    }

%>
<div class="glass-card">
    <h3 class="mb-4 text-warning fw-bold">Monthly Interest Management</h3>


    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        <%= request.getParameter("success") %>
    </div>
    <% } %>

    <div id="monthlyInterest" class="mb-3" style="font-weight:bold; font-size:1.2rem;">
        Current Monthly Interest : <%= monthlyInterest!=0 ? monthlyInterest + " %" : "No current monthly interest" %>
    </div>

    <form action="${pageContext.request.contextPath}/admin/manageInterest" method="POST">
        <label class="form-label">New Interest (%)</label>
        <input class="form-control mb-3" type="text" name="newInterest" required>
        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Update Interest</button>
        </div>
    </form>
</div>
