
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>VaultPay - Add Money</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: #f4f6f9;
        }

        .form-card {
            max-width: 500px;
            margin: 60px auto;
            padding: 30px;
            border-radius: 15px;
            background: white;
        }
    </style>
</head>

<body>

<div class="container">

    <div class="form-card shadow">

        <h3 class="text-center mb-4">Add Money to Wallet</h3>

        <!-- Success Message -->
        <% if (request.getAttribute("successMessage") != null) { %>
            <div class="alert alert-success">
                <%= request.getAttribute("successMessage") %>
            </div>
        <% } %>

        <!-- Error Message -->
        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">
                <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <!-- Add Money Form -->
        <form action="${pageContext.request.contextPath}/wallet/add-money/${userId}"
              method="post">

            <div class="mb-3">

                <label class="form-label">Enter Amount (₹)</label>

                <input type="number"
                       name="amount"
                       class="form-control"
                       min="1"
                       step="0.01"
                       placeholder="Enter amount"
                       required>

            </div>

            <button type="submit" class="btn btn-primary w-100">
                Add Money
            </button>

        </form>

        <!-- Back to Dashboard -->
        <div class="text-center mt-3">

            <a href="${pageContext.request.contextPath}/wallet/dashboard/${userId}">
                Back to Dashboard
            </a>

        </div>

    </div>

</div>

</body>
</html>
