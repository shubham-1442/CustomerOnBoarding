<%@ page contentType="text/html;charset=UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<html>
<head>
<title>Bank Admin Login 🔐</title>
<style>
body {
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	background: linear-gradient(135deg, #ffecd2, #fcb69f);
	display: flex;
	height: 100vh;
	justify-content: center;
	align-items: center;
	margin: 0;
	perspective: 1500px;
}

/* Glassmorphic Login Card with bank vibes */
.login-container {
	background: #ffd9b8;
	width: 400px;
	max-width: 100%;
	box-shadow: inset 0 0 50px #ff9475;
	backdrop-filter: blur(10px);
	-webkit-backdrop-filter: blur(10px);
	border-radius: 20px;
	/*border: 1px solid rgba(255, 255, 255, 0.18);*/
	text-align: center;
	padding: 35px 40px;
	transition: transform 0.5s ease, box-shadow 0.5s ease;
}

.login-container:hover {
	transform: scale(1.03);
	/*box-shadow: 0 0 40px 5px rgba(46, 204, 113, 0.7);*/
}

h2 {
	font-weight: 700;
	margin-bottom: 25px;
	color: #333;
	text-shadow: 2px 2px 6px rgba(0, 0, 0, 0.3);
	letter-spacing: 1px;
	text-align: center;
}

label {
	font-weight: 600;
	display: block;
	margin-top: 20px;
	/*color: #dff9fb;*/
	font-size: 15px;
}

/* Add emoji icons before label text */
label[for="username"]::before {
	content: "👤 ";
}

label[for="password"]::before {
	content: "🔒 ";
}

input[type="text"], input[type="password"] {
	width: 90%;
	padding: 14px;
	margin: 10px 0 20px 0;
	border: none;
	border-radius: 12px;
	font-size: 15px;
	background: rgba(255, 255, 255, 0.7);
	color: #f0f0f0;
	box-shadow: inset 2px 2px 5px rgba(0, 0, 0, 0.1), inset -2px -2px 5px
		outline: none;
	transition: background 0.2s ease, box-shadow 0.2s ease;
}

input::placeholder {
	color: rgba(255, 255, 255, 0.7);
}

input:focus {
	background: rgba(255, 255, 255, 0.3);
	box-shadow: 0 0 8px 2px #2ecc71;
	color: #000;
}

button {
	width: 95%;
	padding: 14px;
	background: linear-gradient(135deg, #ff6f61, #e94e3d);
	color: white;
	border: none;
	border-radius: 14px;
	font-size: 18px;
	font-weight: 600;
	cursor: pointer;
	margin-top: 15px;
	box-shadow: 0 8px 20px rgba(255, 111, 97, 0.6);
	transition: transform 0.3s ease, box-shadow 0.3s ease;
}

button:hover {
	transform: translateY(-3px) scale(1.05);
	box-shadow: 0 12px 30px rgba(46, 204, 113, 0.9);
}

.error-message {
	color: #ff6b6b;
	margin-top: 15px;
	text-align: center;
	font-weight: 700;
	font-size: 14px;
	text-shadow: 0 0 3px #ff6b6b;
	user-select: none;
}
</style>
</head>
<body>

	<div class="login-container">
		<h2>Bank Admin Login 🔐</h2>

		<form action="/admin-dashboard-auth" method="post">
			<label for="username">Username</label> <input type="text"
				id="username" name="username" required placeholder="Enter username" />

			<label for="password">Password</label> <input type="password"
				id="password" name="password" required placeholder="Enter password" />

			<button type="submit">Login 🔑</button>
		</form>

		<c:if test="${not empty error}">
			<p class="error-message">⚠️ ${error}</p>
		</c:if>
	</div>

</body>
</html>
