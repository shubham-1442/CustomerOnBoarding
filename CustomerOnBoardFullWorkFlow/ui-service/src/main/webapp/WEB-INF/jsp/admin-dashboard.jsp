<%@ page contentType="text/html;charset=UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<html>
<head>
<title>Admin Dashboard</title>
<style>
    body {
        margin: 0;
        padding: 0 20px;
        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        background: linear-gradient(135deg, #ffecd2, #fcb69f);
        min-height: 100vh;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: flex-start;
        perspective: 1500px; /* 3D Perspective */
    }

    h2 {
        margin: 25px 0;
        color: #333;
        text-shadow: 2px 2px 6px rgba(0,0,0,0.3);
        letter-spacing: 1px;
        text-align: center;
        font-size: 28px;
    }

    table {
        border-collapse: separate;
        border-spacing: 0;
        width: 95%;
        max-width: 900px;
        margin: 0 auto 40px;
        background: rgba(255, 255, 255, 0.15);
        border-radius: 20px;
        box-shadow: 0 20px 50px rgba(0, 0, 0, 0.3);
        backdrop-filter: blur(15px);
        overflow: hidden;
        transition: transform 0.5s ease, box-shadow 0.5s ease;
    }

    table:hover {
        transform: rotateY(10deg) rotateX(5deg) scale(1.03);
        box-shadow: 0 30px 70px rgba(0, 0, 0, 0.5);
    }

    th, td {
        padding: 14px 16px;
        text-align: center;
        font-size: 15px;
        color: #333;
        user-select: none;
    }

    th {
        background: linear-gradient(135deg, #ff6f61, #e94e3d);
        color: white;
        font-weight: 600;
        letter-spacing: 0.5px;
    }

    tr:nth-child(even) {
        background: rgba(255, 255, 255, 0.25);
    }

    tr:hover {
        background: rgba(255, 111, 97, 0.15);
        transition: background-color 0.2s ease-in-out;
    }

    input[type="text"] {
        padding: 10px 12px;
        border: none;
        border-radius: 10px;
        width: 140px;
        font-size: 14px;
        background: rgba(255, 255, 255, 0.9);
        box-shadow: inset 2px 2px 5px rgba(0,0,0,0.1), inset -2px -2px 5px rgba(255,255,255,0.7);
        outline: none;
        transition: transform 0.2s ease, box-shadow 0.2s ease;
    }

    input[type="text"]:focus {
        transform: scale(1.03);
        box-shadow: inset 2px 2px 8px rgba(0,0,0,0.2), inset -2px -2px 8px rgba(255,255,255,0.9);
    }

    button {
        padding: 10px 16px;
        background: linear-gradient(135deg, #ff6f61, #e94e3d);
        color: white;
        border: none;
        border-radius: 12px;
        font-size: 14px;
        cursor: pointer;
        font-weight: 600;
        margin-top: 0;
        box-shadow: 0 8px 20px rgba(255, 111, 97, 0.6);
        transition: transform 0.3s ease, box-shadow 0.3s ease;
    }

    button:hover {
        transform: translateY(-3px) scale(1.05);
        box-shadow: 0 12px 25px rgba(255, 111, 97, 0.8);
    }

    form {
        display: inline-block;
        margin: 0;
    }

    form[action="/decline-kyc"] button {
        background: linear-gradient(135deg, #dc3545, #b02a37);
        box-shadow: 0 8px 20px rgba(220, 53, 69, 0.6);
    }

    form[action="/decline-kyc"] button:hover {
        background: linear-gradient(135deg, #c82333, #911d26);
        box-shadow: 0 12px 25px rgba(200, 35, 51, 0.8);
    }

    .message {
        text-align: center;
        margin-bottom: 20px;
        font-weight: 600;
        font-size: 15px;
        text-shadow: 1px 1px 2px rgba(0,0,0,0.1);
    }

    .message.success {
        color: #28a745;
    }

    .message.error {
        color: #dc3545;
    }

    /* Responsive for small devices */
    @media (max-width: 768px) {
        table {
            font-size: 14px;
        }
        input[type="text"] {
            width: 100px;
        }
        button {
            padding: 8px 12px;
            font-size: 13px;
        }
    }
</style>
</head>
<body>

    <h2>KYC Submissions</h2>

    <c:if test="${not empty error}">
        <p class="message error">${error}</p>
    </c:if>
    <c:if test="${not empty message}">
        <p class="message success">${message}</p>
    </c:if>

    <table>
        <tr>
            <th>Customer ID</th>
            <th>Status</th>
            <th>Actions</th>
        </tr>

        <c:forEach var="kyc" items="${kycList}">
            <tr>
                <td>${kyc.customerId}</td>
                <td>${kyc.status}</td>
                <td>
                    <form method="post" action="/verify-kyc">
                        <input type="hidden" name="kycId" value="${kyc.id}" />
                        <button type="submit">Verify</button>
                    </form>

                    <form method="post" action="/decline-kyc" style="margin-left: 10px;">
                        <input type="hidden" name="kycId" value="${kyc.id}" />
                        <input type="text" name="reason" placeholder="Reason" required />
                        <button type="submit">Decline</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>

</body>
</html>
