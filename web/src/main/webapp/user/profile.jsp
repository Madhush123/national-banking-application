<%@ page import="lk.cleox.bank.app.core.model.User" %>
<%@ page import="java.util.Optional" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    Optional<User> userOpt = (Optional<User>) session.getAttribute("user");
    if (userOpt == null || userOpt.isEmpty()) {
        response.sendRedirect("/index.jsp");
        return;
    }
    User user = userOpt.get();
%>

<div class="glass-card p-4">
    <h3 class="mb-4 text-warning fw-bold">Update Profile</h3>

    <% if (request.getParameter("error") != null) { %>
    <div class="alert alert-danger text-white bg-danger bg-opacity-75 border-0">
        <%= request.getParameter("error") %>
    </div>
    <% } else if (request.getParameter("success") != null) { %>
    <div class="alert alert-success text-white bg-success bg-opacity-75 border-0">
        <%= request.getParameter("success") %>
    </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/updateProfile" method="post" class="needs-validation" novalidate>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Full Name</label>
                <input type="text"  class="form-control glass-input" name="full_name" value="<%=user.getFirstName()%> <%=user.getLastName()%>" required >
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Email Address</label>
                <input type="text"  class="form-control glass-input" name="email" value="<%=user.getEmail()%>" required>
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Mobile Number</label>
                <input type="text" name="mobile" class="form-control" required value="<%= user.getContact() %>" required>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">NIC Number</label>
                <input type="text"  class="form-control glass-input" name="nic" value="<%=user.getNic()!=null?user.getNic():""%>" placeholder="ex. 200243243694" required>
            </div>
        </div>


        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label text-white">Address Line 1</label>
                <input type="text" class="form-control glass-input" name="address_line_1" value="<%=user.getAddressLine1()!=null?user.getAddressLine1():""%>" placeholder="Ex. 123 Main St" required>
            </div>
            <div class="col-md-6">
                <label class="form-label text-white">Address Line 2</label>
                <input type="text"  class="form-control glass-input" name="address_line_2" value="<%=user.getAddressLine2()!=null?user.getAddressLine2():""%>" placeholder=" Ex. Colombo" required>
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label class="form-label">City</label>
                <input type="text"  class="form-control glass-input" name="city" value="<%=user.getCity()!=null?user.getCity():""%>" placeholder=" Ex. Colombo" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">Postal Code</label>
                <input type="text"  class="form-control glass-input" name="postal_code" value="<%=user.getPostalCode()!=null?user.getPostalCode():""%>" placeholder=" Ex. 4476" required>
            </div>
        </div>

        <div class="row mb-3">
            <div class="col-md-6">
                <label  class="form-label">New Password </label>
                <input type="password" name="password" class="form-control" >
            </div>
            <div class="col-md-6">
                <label  class="form-label">Confirm Password </label>
                <input type="password" name="confirm_password" class="form-control">
            </div>
        </div>

        <div class="d-grid">
            <button type="submit" class="btn btn-warning text-primary fw-bold">Update Profile</button>
        </div>

    </form>

</div>
