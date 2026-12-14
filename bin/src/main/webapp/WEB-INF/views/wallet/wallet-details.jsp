
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>VaultPay - Wallet Details</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
    <style>
        body {
            background: #f4f6f9;
        }
        .details-card {
            max-width: 600px;
            margin: 60px auto;
            padding: 30px;
            border-radius: 15px;
            background: white;
        }
        .detail-row {
            padding: 12px 0;
            border-bottom: 1px solid #eee;
        }
    </style>
</head>
<body>

<div class="container">
    <div class="details-card shadow">

        <h3 class="text-center mb-4">Wallet Details</h3>

        <div class="detail-row">
            <strong>Wallet ID:</strong>
            <span>${wallet.walletId}</span>
        </div>

        <div class="detail-row">
            <strong>User ID:</strong>
            <span>${wallet.userId}</span>
        </div>

        <div class="detail-row">
            <strong>Balance:</strong>
            <span>₹ ${wallet.balance}</span>
        </div>

        <div class="detail-row">
            <strong>Currency:</strong>
            <span>${wallet.currency}</span>
        </div>

        <div class="detail-row">
            <strong>Status:</strong>
            <span>${wallet.status}</span>
        </div>

        <div class="detail-row">
            <strong>Created At:</strong>
            <span>${wallet.createdAt}</span>
        </div>

        <div class="detail-row">
            <strong>Last Updated:</strong>
            <span>${wallet.updatedAt}</span>
        </div>

        <div class="text-center mt-4">
            <a href="${pageContext.request.contextPath}/wallet/dashboard/${userId}"
               class="btn btn-primary">
                Back to Dashboard
            </a>
        </div>

    </div>
</div>

</body>
</html>
