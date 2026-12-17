
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>VaultPay - Wallet Dashboard</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: #f4f6f9;
            font-family: Arial, sans-serif;
        }

        .navbar {
            background: #14213d;
        }

        .dashboard-container {
            margin-top: 40px;
        }

        .balance-card {
            background: linear-gradient(135deg, #14213d, #2563eb);
            color: white;
            border-radius: 15px;
            padding: 30px;
        }

        .feature-card {
            border: none;
            border-radius: 12px;
            transition: 0.3s;
        }

        .feature-card:hover {
            transform: translateY(-5px);
        }

        .balance {
            font-size: 36px;
            font-weight: bold;
        }
    </style>
</head>

<body>

<nav class="navbar navbar-dark">
    <div class="container">
        <a class="navbar-brand fw-bold" href="#">VaultPay</a>
        <span class="text-white">Wallet Dashboard</span>
    </div>
</nav>

<div class="container dashboard-container">

    <h2 class="mb-4">Welcome to Your Wallet</h2>

    <!-- Success Message -->
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success">
            ${successMessage}
        </div>
    </c:if>

    <!-- Error Message -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger">
            ${errorMessage}
        </div>
    </c:if>

    <!-- Wallet Balance -->
    <div class="balance-card shadow mb-4">
        <h5>Available Balance</h5>

        <div class="balance">
            ₹ ${wallet.balance}
        </div>

        <p class="mb-0">Wallet Status: ${wallet.status}</p>
        <p class="mb-0">Currency: ${wallet.currency}</p>
    </div>

    <!-- Wallet Features -->
    <div class="row g-4">

        <div class="col-md-4">
            <div class="card feature-card shadow-sm p-4">
                <h5>Add Money</h5>
                <p>Add funds to your digital wallet.</p>

                <a href="${pageContext.request.contextPath}/wallet/add-money/${userId}"
                   class="btn btn-primary">
                    Add Money
                </a>
            </div>
        </div>

        <div class="col-md-4">
            <div class="card feature-card shadow-sm p-4">
                <h5>Wallet Balance</h5>
                <p>Check your current wallet balance.</p>

                <a href="${pageContext.request.contextPath}/wallet/balance/${userId}"
                   class="btn btn-success">
                    View Balance
                </a>
            </div>
        </div>

        <div class="col-md-4">
            <div class="card feature-card shadow-sm p-4">
                <h5>Wallet Details</h5>
                <p>View your wallet information.</p>

                <a href="${pageContext.request.contextPath}/wallet/details/${userId}"
                   class="btn btn-dark">
                    View Details
                </a>
            </div>
        </div>

    </div>

    <!-- Recent Transactions -->
    <div class="card shadow-sm mt-5 p-4">
        <h4>Recent Transactions</h4>

        <p class="text-muted">
            Your recent wallet transactions will appear here
            after transaction module integration.
        </p>
    </div>

</div>

</body>
</html>
