<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Redirecting...</title>
    <style>
        body {
            background: #f5f7fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            display: flex;
            align-items: center;
            justify-content: center;
            height: 100vh;
            margin: 0;
        }

        .message-box {
            text-align: center;
            background: white;
            padding: 30px 50px;
            border-radius: 12px;
            box-shadow: 0 0 15px rgba(0, 0, 0, 0.1);
            color: #333;
        }

        .message-box h2 {
            margin-bottom: 15px;
            font-size: 20px;
        }

        .redirect-note {
            font-size: 14px;
            color: #888;
        }
    </style>

    <script type="text/javascript">
        window.onload = function() {
            alert("${message}");
            window.location.href = "${redirectUrl}";
        };
    </script>
</head>
<body>
    <div class="message-box">
        <h2>Please wait...</h2>
        <p class="redirect-note">You are being redirected to the next page.</p>
    </div>
</body>
</html>
