<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    String customerId = request.getParameter("customerId");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>🔐 Verify OTP - Secure Banking</title>
  <style>
    @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap');

    * {
      box-sizing: border-box;
      margin: 0;
      padding: 0;
      font-family: 'Poppins', sans-serif;
    }

    body, html {
      height: 100%;
      background: #ffe6d0;
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 20px;
    }

    .container {
      background: #ffd9b8;
      border-radius: 15px;
      box-shadow: 0 10px 20px rgba(0,0,0,0.1);
      width: 400px;
      max-width: 100%;
      padding: 40px 50px;
      box-shadow: inset 0 0 50px #ff9475;
      text-align: center;
    }

    h2 {
      font-weight: 600;
      font-size: 28px;
      margin-bottom: 20px;
      color: #382f2f;
      text-shadow: 1px 1px 2px #ffa07a;
    }

    .subtitle {
      font-size: 16px;
      margin-bottom: 30px;
      color: #6e4a3e;
      font-style: italic;
    }

    form {
      display: flex;
      flex-direction: column;
      gap: 20px;
      text-align: left;
    }

    label {
      font-weight: 600;
      color: #59392e;
      margin-bottom: 6px;
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
    }

    input[type="text"] {
      padding: 12px 18px;
      border-radius: 12px;
      border: none;
      box-shadow: 0 5px 10px #ff9a7a;
      font-size: 16px;
      outline: none;
      transition: box-shadow 0.3s ease;
    }

    input[type="text"]:focus {
      box-shadow: 0 5px 20px #ff6845;
      background: #fff4e6;
    }

    button {
      padding: 14px;
      border: none;
      border-radius: 12px;
      background: #ff5742;
      color: white;
      font-weight: 600;
      font-size: 18px;
      cursor: pointer;
      box-shadow: 0 5px 15px #ff3d2a;
      transition: background 0.3s ease;
      margin-top: 10px;
    }

    button:hover {
      background: #e03e1a;
    }

    .message {
      margin-top: 20px;
      padding: 10px;
      border-radius: 10px;
      font-weight: 600;
      text-align: center;
      font-size: 14px;
    }

    .success {
      background-color: #d4edda;
      color: #155724;
      box-shadow: 0 0 10px #a2d5a1;
    }

    .error {
      background-color: #f8d7da;
      color: #721c24;
      box-shadow: 0 0 10px #e3999c;
    }

    @media (max-width: 450px) {
      .container {
        padding: 30px 25px;
      }
    }
  </style>
</head>
<body>
  <div class="container">
    <h2>🔐 Verify OTP</h2>
    <p class="subtitle">Enter the One-Time Password sent to your registered Gmail 📱</p>
    <form action="/verify-otp" method="post">
      <label for="customerId">🆔 Customer ID</label>
      <input type="text" id="customerId" name="customerId" placeholder="Enter Customer ID" value="<%= customerId != null ? customerId : "" %>" required />
      
      <label for="otp">🔑 OTP Code</label>
      <input type="text" id="otp" name="otp" placeholder="Enter OTP" maxlength="6" required />
      
      <button type="submit">✅ Verify</button>
    </form>

    <c:if test="${not empty message}">
      <div class="message success">🎉 ${message}</div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="message error">⚠️ ${error}</div>
    </c:if>
  </div>
</body>
</html>
