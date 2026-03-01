<%@ page contentType="text/html;charset=UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<html>
<head>
<title>Customer Dashboard 🏦</title>
<style>
/* Reset & base */
* {
	box-sizing: border-box;
}

body {
	margin: 0;
	padding: 0;
	font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
	background: linear-gradient(135deg, #ffecd2, #fcb69f);
	min-height: 100vh;
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 40px 20px;
	color: #222;
}

h2, h3 {
	color: #2c3e50;
	text-align: center;
	text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.15);
	margin-bottom: 0.5em;
}

table, form {
	background: #ffd9b8;
    box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
    width: 400px;
    max-width: 100%;
    box-shadow: inset 0 0 50px #ff9475;
    text-align: center;
    padding: 20px 20px;
    border-radius: 18px;
    backdrop-filter: blur(10px);
    width: 100%;
    max-width: 750px;
    margin-top: 25px;
}

table:hover, form:hover {
	transform: rotateY(3deg) rotateX(2deg) scale(1.03);
	/*box-shadow: 0 25px 60px rgba(0, 0, 0, 0.3);*/
}

table {
	border-collapse: collapse;
	overflow: hidden;
	user-select: none;
}

th, td {
	padding: 14px 18px;
	border-bottom: 1px solid rgba(255, 255, 255, 0.25);
	background: rgba(255, 255, 255, 0.1);
	font-size: 1rem;
}

th {
	background: #ffd9b8;
	box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
	width: 400px;
	max-width: 100%;
	box-shadow: inset 0 0 50px #ff9475;
	text-align: center;
}

label {
	font-weight: 600;
	color: #34495e;
	display: block;
	margin-top: 18px;
	font-size: 1.05rem;
	user-select: none;
}

select, input[type="file"] {
	width: 100%;
	padding: 12px 14px;
	margin-top: 8px;
	border: none;
	border-radius: 12px;
	background: rgba(255, 255, 255, 0.95);
	outline: none;
	font-size: 1rem;
	box-shadow: inset 2px 2px 6px rgba(0, 0, 0, 0.12), inset -2px -2px 6px
		rgba(255, 255, 255, 0.85);
	transition: transform 0.25s ease, box-shadow 0.25s ease;
	cursor: pointer;
}

select:focus, input[type="file"]:focus {
	transform: scale(1.04);
	box-shadow: inset 3px 3px 10px rgba(0, 0, 0, 0.25), inset -3px -3px 10px
		rgba(255, 255, 255, 0.9);
}

button[type="submit"] {
	width: 100%;
	padding: 16px;
	background: linear-gradient(135deg, #28a745, #218838);
	color: white;
	border: none;
	border-radius: 16px;
	font-size: 1.15rem;
	cursor: pointer;
	margin-top: 28px;
	box-shadow: 0 10px 25px rgba(40, 167, 69, 0.6);
	font-weight: 600;
	letter-spacing: 0.03em;
	transition: transform 0.3s ease, box-shadow 0.3s ease;
}

button[type="submit"]:hover {
	transform: translateY(-3px) scale(1.07);
	box-shadow: 0 14px 30px rgba(40, 167, 69, 0.9);
}

.preview img, .preview a {
	max-height: 110px;
	margin-top: 12px;
	border: 1.8px solid #bbb;
	padding: 6px;
	border-radius: 10px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
	display: inline-block;
	user-select: none;
	transition: box-shadow 0.3s ease;
}

.preview a {
	color: #2e86de;
	font-weight: 600;
	text-decoration: none;
}

.preview a:hover {
	text-decoration: underline;
	box-shadow: 0 6px 18px rgba(46, 134, 222, 0.4);
}

.message {
	margin-top: 28px;
	font-weight: 700;
	padding: 14px 18px;
	border-radius: 14px;
	text-align: center;
	font-size: 1.1rem;
	max-width: 750px;
	user-select: none;
	box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.message.error {
	background: rgba(255, 77, 79, 0.12);
	color: #cc1e1e;
	border: 1.5px solid #cc1e1e;
}

.message.success {
	background: rgba(40, 167, 69, 0.12);
	color: #217c24;
	border: 1.5px solid #217c24;
}
</style>

<script>
        function updateDropdowns() {
            const selects = document.querySelectorAll("select.doc-type");
            const selectedValues = Array.from(selects).map(s => s.value).filter(v => v);

            selects.forEach(select => {
                const currentValue = select.value;
                select.innerHTML = "<option value='' disabled>Select Document Type</option>";

                const options = ["AADHAR", "PAN", "PHOTO"];
                options.forEach(opt => {
                    if (!selectedValues.includes(opt) || opt === currentValue) {
                        const option = document.createElement("option");
                        option.value = opt;
                        option.text = opt.charAt(0) + opt.slice(1).toLowerCase();
                        if (opt === currentValue) option.selected = true;
                        select.appendChild(option);
                    }
                });
            });
        }

        function validateForm() {
            const types = [
                document.querySelector("select[name='documentType1']").value,
                document.querySelector("select[name='documentType2']").value,
                document.querySelector("select[name='documentType3']").value
            ];

            const isUnique = new Set(types).size === types.length;
            if (!isUnique) {
                alert("⚠️ Each Document Type must be unique (Aadhar, PAN, Photo).");
                return false;
            }

            return true;
        }

        function previewFile(input, previewId) {
            const file = input.files[0];
            const preview = document.getElementById(previewId);
            preview.innerHTML = '';

            if (file) {
                const fileType = file.type;

                if (fileType.startsWith('image/')) {
                    const img = document.createElement('img');
                    img.src = URL.createObjectURL(file);
                    img.className = 'preview-img';
                    img.onload = () => URL.revokeObjectURL(img.src);
                    preview.appendChild(img);
                } else if (fileType === 'application/pdf') {
                    const link = document.createElement('a');
                    link.href = URL.createObjectURL(file);
                    link.target = '_blank';
                    link.innerText = '📄 View PDF';
                    preview.appendChild(link);
                } else {
                    preview.innerText = 'Unsupported file type.';
                }
            }
        }

        window.onload = () => {
            updateDropdowns();
            document.querySelectorAll("select.doc-type").forEach(select => {
                select.addEventListener("change", updateDropdowns);
            });

            document.querySelector("form").addEventListener("submit", function (e) {
                if (!validateForm()) {
                    e.preventDefault();
                }
            });
        };
    </script>
</head>
<body>

	<h2>Welcome! 👋</h2>

	<table>
		<tr>
			<th>Email 📧</th>
			<td>${customer.email}</td>
		</tr>
		<tr>
			<th>Phone 📞</th>
			<td>${customer.phone}</td>
		</tr>
		<tr>
			<th>Date of Birth 🎂</th>
			<td>${customer.dob}</td>
		</tr>
		<tr>
			<th>PAN 🆔</th>
			<td>${customer.pan}</td>
		</tr>
		<tr>
			<th>Aadhar 🏷️</th>
			<td>${customer.aadhar}</td>
		</tr>
	</table>

	<h3>Upload KYC Documents 📑</h3>

	<form method="post" action="/upload-kyc" enctype="multipart/form-data">
		<input type="hidden" name="customerId" value="${customer.customerId}" />
		<input type="hidden" name="documentNumber" value="${customer.aadhar}" />

		<label>Document Type 📋:</label> <select name="documentType1"
			class="doc-type" required>
			<option value="" disabled selected>Select Document Type</option>
			<option value="AADHAR">Aadhar</option>
			<option value="PAN">PAN</option>
			<option value="PHOTO">Photo</option>
		</select> <label>Upload File 📤:</label> <input type="file" name="aadharImage"
			accept="image/*,application/pdf"
			onchange="previewFile(this, 'preview1')" required />
		<div id="preview1" class="preview"></div>

		<label>Document Type 📋:</label> <select name="documentType2"
			class="doc-type" required>
			<option value="" disabled selected>Select Document Type</option>
			<option value="AADHAR">Aadhar</option>
			<option value="PAN">PAN</option>
			<option value="PHOTO">Photo</option>
		</select> <label>Upload File 📤:</label> <input type="file" name="panImage"
			accept="image/*,application/pdf"
			onchange="previewFile(this, 'preview2')" required />
		<div id="preview2" class="preview"></div>

		<label>Document Type 📋:</label> <select name="documentType3"
			class="doc-type" required>
			<option value="" disabled selected>Select Document Type</option>
			<option value="AADHAR">Aadhar</option>
			<option value="PAN">PAN</option>
			<option value="PHOTO">Photo</option>
		</select> <label>Upload File 📤:</label> <input type="file"
			name="personalImage" accept="image/*,application/pdf"
			onchange="previewFile(this, 'preview3')" required />
		<div id="preview3" class="preview"></div>

		<button type="submit">Upload ⬆️</button>
	</form>

	<c:if test="${not empty error}">
		<p class="message error">❌ ${error}</p>
	</c:if>

	<c:if test="${not empty success}">
		<p class="message success">✅ ${success}</p>
	</c:if>

</body>
</html>
