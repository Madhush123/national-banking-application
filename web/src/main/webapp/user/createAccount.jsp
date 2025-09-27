<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%

    Optional<User> userOpt = (Optional<User>) request.getSession().getAttribute("user");
    if (userOpt == null|| !userOpt.isPresent()) {
        response.sendRedirect("index.jsp");
        return;
    }

%>
<div class="glass-card">
    <h3 class="mb-4 text-warning fw-bold">Open a New Bank Account</h3>


    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        Account successfully created!
    </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/user/createAccount" method="POST">


        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Account Type</label>
                <select name="account_type" class="form-select glass-input text-dark" required>
                    <option value="" disabled selected>Select account type</option>
                    <option value="SAVING">Saving</option>
                    <option value="CURRENT">Current</option>
                </select>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Initial Deposit (LKR)</label>
                <input type="number" name="initialDeposit" class="form-control glass-input" min="1000" required placeholder="Eg: 5000">
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Full Name</label>
                <input type="text"  class="form-control glass-input" name="full_name" value="<%=userOpt.get().getFirstName()%> <%=userOpt.get().getLastName()%>" disabled>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Email Address</label>
                <input type="text"  class="form-control glass-input" name="email" value="<%=userOpt.get().getEmail()%>" disabled>
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Mobile Number</label>
                <input type="number"  class="form-control glass-input" name="mobile" value="<%=userOpt.get().getContact()%>" disabled>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">NIC Number</label>
                <input type="text"  class="form-control glass-input" name="nic" value="<%=userOpt.get().getNic()!=null?userOpt.get().getNic():""%>" placeholder="ex. 200243243694" required>
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Address Line 1</label>
                <input type="text"  class="form-control glass-input" name="address_line_1" value="<%=userOpt.get().getAddressLine1()!=null?userOpt.get().getAddressLine1():""%>" placeholder="Ex. 123 Main St" required>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Address Line 2</label>
                <input type="text"  class="form-control glass-input" name="address_line_2" value="<%=userOpt.get().getAddressLine2()!=null?userOpt.get().getAddressLine2():""%>" placeholder=" Ex. Colombo" required>

            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label">City</label>
                <input type="text"  class="form-control glass-input" name="city" value="<%=userOpt.get().getCity()!=null?userOpt.get().getCity():""%>" placeholder=" Ex. Colombo" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">Postal Code</label>
                <input type="text"  class="form-control glass-input" name="postal_code" value="<%=userOpt.get().getPostalCode()!=null?userOpt.get().getPostalCode():""%>" placeholder=" Ex. 4476" required>
            </div>
        </div>

        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Create Account</button>
        </div>
    </form>
</div>
