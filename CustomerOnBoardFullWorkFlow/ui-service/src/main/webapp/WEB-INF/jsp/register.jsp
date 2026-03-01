
<%@ page contentType="text/html;charset=UTF-8"%>
<html>
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1" />
<title>Customer Registration</title>
<style>
@import
	url('https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap')
	;

* {
	box-sizing: border-box;
	margin: 0;
	padding: 0;
	font-family: 'Poppins', sans-serif;
}

body, html {
	height: 100%;
	background: #ffe6d0;
}

.container {
	display: flex;
	min-height: 100vh;
	max-width: 1000px;
	margin: 40px auto;
	background: #ffd9b8;
	border-radius: 15px;
	box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
	overflow: hidden;
}

.form-container {
	flex: 1;
	padding: 40px 50px;
	background: #ffbfa1;
	box-shadow: inset 0 0 50px #ff9475;
	display: flex;
	flex-direction: column;
	justify-content: center;
}

.form-container h2 {
	font-weight: 600;
	font-size: 28px;
	margin-bottom: 25px;
	color: #382f2f;
	text-align: center;
	text-shadow: 1px 1px 2px #ffa07a;
}

.form-container form {
	display: flex;
	flex-direction: column;
	gap: 2px;
}

.form-container input[type="text"], .form-container input[type="email"],
	.form-container input[type="tel"], .form-container input[type="date"] {
	padding: 12px 18px;
	border-radius: 12px;
	border: none;
	box-shadow: 0 5px 10px #ff9a7a;
	font-size: 16px;
	outline: none;
	transition: box-shadow 0.3s ease;
}

.form-container input[type="text"]:focus, .form-container input[type="email"]:focus,
	.form-container input[type="tel"]:focus, .form-container input[type="date"]:focus
	{
	box-shadow: 0 5px 20px #ff6845;
}

.form-container button {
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
}

.form-container button:hover {
	background: #e03e1a;
}

.info-container {
	flex: 1;
	background: #fff1e9;
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	padding: 40px;
	text-align: center;
	color: #663c2f;
}

.info-container img {
	max-width: 100%;
	border-radius: 20px;
	box-shadow: 0 10px 30px rgba(255, 121, 69, 0.3);
	margin-bottom: 30px;
}

.info-container h1 {
	font-size: 32px;
	font-weight: 700;
	margin-bottom: 15px;
	color: #bb5531;
	text-shadow: 1px 1px 2px #ffbc9a;
}

.info-container p {
	font-size: 18px;
	line-height: 1.5;
	max-width: 360px;
	font-style: italic;
	color: #9c6441;
}

@media ( max-width : 850px) {
	.container {
		flex-direction: column;
		max-width: 450px;
	}
	.info-container {
		padding: 30px 20px 50px 20px;
	}
}
</style>

<script>
	async function registerCustomer(event) {
		event.preventDefault();

		const customer = {
			name : document.getElementById("name").value.trim(),
			email : document.getElementById("email").value.trim(),
			address : document.getElementById("address").value.trim(),
			phone : document.getElementById("phone").value.trim(),
			dob : document.getElementById("dob").value,
			pan : document.getElementById("pan").value.trim(),
			aadhar : document.getElementById("aadhar").value.trim()
		};

		try {
			const response = await fetch("http://localhost:8082/customer/register", {
				method : "POST",
				headers : {
					"Content-Type" : "application/json"
				},
				body : JSON.stringify(customer)
			});

			const data = await response.text();

			if (response.ok) {
				alert(data);
				const customerIdMatch = data.match(/ID:\s*([a-zA-Z0-9\-]+)/);
				if (customerIdMatch && customerIdMatch[1]) {
					const customerId = customerIdMatch[1];
					window.location.href = `/verify-otp?customerId=${customerId}`;
				} else {
					alert("Registration successful, but unable to extract Customer ID.");
					window.location.href = "/verify-otp";
				}
			} else {
				document.getElementById("error").innerText = data;
			}

		} catch (error) {
			document.getElementById("error").innerText = "Server error: "
					+ error;
		}
	}
</script>

</head>
<body>

	<div class="container">
		<div class="form-container">
			<h2>Customer Registration</h2>
			<form onsubmit="registerCustomer(event)">
				<input type="text" id="name" placeholder="Name" required /><br />
				<input type="email" id="email" placeholder="Email" required /><br />
				<input type="text" id="address" placeholder="Address" required /><br />
				<input type="text" id="phone" placeholder="Phone (10 digits)"
					required /><br /> <input type="date" id="dob" required /><br />
				<input type="text" id="pan" placeholder="PAN (10 chars)" required /><br />
				<input type="text" id="aadhar" placeholder="Aadhar (12 digits)"
					required /><br />
				<button type="submit">Register</button>

			</form>
			<p id="error" style="color: red; font-weight: bold;"></p>
		</div>

		<div class="info-container">
			<img src="${pageContext.request.contextPath}/images/customer.png"
				alt="Banking Image" />
			<h1>Welcome to Secure Banking</h1>
			<p>
				💰 <strong>Bank with confidence!</strong> Your financial future
				starts here. 🌟<br /> "Saving today, securing tomorrow." 🔐✨
			</p>
		</div>
	</div>

</body>
</html>