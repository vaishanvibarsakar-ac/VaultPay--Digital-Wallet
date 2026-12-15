
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>VaultPay - Wallet Balance</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <style>
        body {
            background: #f4f6f9;
        }
        .balance-card {
            max-width: 550px;
            margin: 70px auto;
            padding: 35px;
            border-radius: 15px;
            background: white;
            text-align: center;
        }
        .amount {
            font-size: 38px;
            font-weight: bold;
            color: #198754;
        }
    </style>
</head>
<body>

<div class="container">
    <div class="balance-card shadow">

        <h3 class="mb-4">Wallet Balance</h3>

        <p class="text-muted">Your Available Balance</p>

        <div class="amount">
            ₹ ${wallet.balance}
        </div>

        <hr>

        <p>Wallet Status: <strong>${wallet.status}</strong></p>
        <p>Currency: <strong>${wallet.currency}</strong></p>

        <a href="${pageContext.request.contextPath}/wallet/dashboard/${userId}"
           class="btn btn-primary mt-3">
            Back to Dashboard
        </a>

    </div>
</div>

</body>
</html>
