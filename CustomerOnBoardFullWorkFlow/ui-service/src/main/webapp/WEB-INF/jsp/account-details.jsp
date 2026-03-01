<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
<title>Account Details</title>
<style>
    body {
        margin: 0;
        padding: 0;
        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        background: linear-gradient(135deg, #ffecd2, #fcb69f);
        height: 100vh;
        display: flex;
        align-items: center;
        justify-content: center;
        perspective: 1500px; /* 3D Perspective */
    }

    .container {
        background: rgba(255, 255, 255, 0.15);
        padding: 40px;
        border-radius: 20px;
        box-shadow: 0 20px 50px rgba(0, 0, 0, 0.3);
        width: 900px;
        text-align: center;
        backdrop-filter: blur(15px);
        transform: rotateY(0deg) rotateX(0deg);
        transition: transform 0.5s ease, box-shadow 0.5s ease;
        max-height: 90vh;
        overflow-y: auto;
    }

    .container:hover {
        transform: rotateY(10deg) rotateX(5deg) scale(1.03);
        box-shadow: 0 30px 70px rgba(0, 0, 0, 0.5);
    }

    h2 {
        margin-bottom: 25px;
        color: #333;
        text-shadow: 2px 2px 6px rgba(0,0,0,0.3);
        letter-spacing: 1px;
        text-align: center;
    }

    table {
        width: 100%;
        border-collapse: collapse;
        background: rgba(255, 255, 255, 0.9);
        border-radius: 12px;
        overflow: hidden;
        box-shadow: inset 2px 2px 5px rgba(0,0,0,0.1), inset -2px -2px 5px rgba(255,255,255,0.7);
    }

    th, td {
        text-align: center;
        padding: 14px;
        border-bottom: 1px solid #e0e0e0;
        font-size: 14px;
    }

    th {
        background: linear-gradient(135deg, #ff6f61, #e94e3d);
        color: white;
        font-weight: 600;
        letter-spacing: 0.5px;
    }

    tr:hover {
        background: linear-gradient(135deg, #ffecd2, #fcb69f);
        transition: background 0.3s ease-in-out;
    }

    .error {
        margin-top: 15px;
        color: #ffe0e0;
        font-weight: bold;
        font-size: 16px;
    }

    a.back-btn {
        display: inline-block;
        margin-top: 30px;
        padding: 14px 30px;
        background: linear-gradient(135deg, #ff6f61, #e94e3d);
        color: white;
        text-decoration: none;
        font-weight: 600;
        font-size: 16px;
        border-radius: 12px;
        box-shadow: 0 8px 20px rgba(255, 111, 97, 0.6);
        transition: transform 0.3s ease, box-shadow 0.3s ease;
        cursor: pointer;
    }

    a.back-btn:hover {
        transform: translateY(-3px) scale(1.05);
        box-shadow: 0 12px 25px rgba(255, 111, 97, 0.8);
    }
</style>
</head>
<body>
    <div class="container">
        <h2>Accounts for Customer: ${customerId}</h2>

        <c:if test="${not empty error}">
            <p class="error">${error}</p>
        </c:if>

        <table>
            <tr>
                <th>Customer ID</th>
                <th>Account Number</th>
                <th>Type</th>
                <th>Balance</th>
                <th>Status</th>
            </tr>
            <c:forEach var="acc" items="${accountList}">
                <tr>
                    <td>${acc.customerId}</td>
                    <td>${acc.accountNumber}</td>
                    <td>${acc.type}</td>
                    <td>${acc.balance}</td>
                    <td>${acc.status}</td>
                </tr>
            </c:forEach>
        </table>

        <a href="admin-dashboard" class="back-btn">Back to Dashboard</a>
    </div>
</body>
</html>
