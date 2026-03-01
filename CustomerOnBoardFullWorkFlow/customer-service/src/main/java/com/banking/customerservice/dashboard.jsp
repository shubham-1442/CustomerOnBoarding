<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Customer Dashboard</title>
    <script>
        function disableUsedOptions() {
            const selects = document.querySelectorAll('.doc-type');
            const selected = new Set();

            selects.forEach(s => selected.add(s.value));

            selects.forEach(select => {
                Array.from(select.options).forEach(opt => {
                    opt.disabled = selected.has(opt.value) && select.value !== opt.value;
                });
            });
        }

        window.onload = function() {
            disableUsedOptions();
            document.querySelectorAll('.doc-type').forEach(select => {
                select.addEventListener('change', disableUsedOptions);
            });
        }
    </script>
</head>
<body>

<h2>Welcome, ${customer.name}!</h2>

<table border="1" cellpadding="8">
    <tr><th>Email</th><td>${customer.email}</td></tr>
    <tr><th>Phone</th><td>${customer.phone}</td></tr>
    <tr><th>Date of Birth</th><td>${customer.dob}</td></tr>
    <tr><th>PAN</th><td>${customer.pan}</td></tr>
    <tr><th>Aadhar</th><td>${customer.aadhar}</td></tr>
</table>

<br/>
<h3>Upload KYC Documents</h3>
<form method="post" action="/upload-kyc" enctype="multipart/form-data">
    <input type="hidden" name="customerId" value="${customer.customerId}" />

    <label>Aadhar Type:</label>
    <select name="documentType" class="doc-type">
        <option value="AADHAR">Aadhar</option>
        <option value="PAN">PAN</option>
        <option value="PHOTO">Photo</option>
    </select><br/><br/>

    <label>Document Number:</label>
    <input type="text" name="documentNumber" required /><br/><br/>

    <label>Aadhar Image:</label>
    <input type="file" name="aadharImage" required /><br/><br/>

    <label>PAN Image:</label>
    <input type="file" name="panImage" required /><br/><br/>

    <label>Personal Photo:</label>
    <input type="file" name="personalImage" required /><br/><br/>

    <button type="submit">Upload</button>
</form>

<c:if test="${not empty kyc}">
    <h3>KYC Status: ${kyc.status}</h3>
    <c:choose>
        <c:when test="${kyc.status == 'VERIFIED'}">
            <p style="color:green;">KYC Verified ✅</p>
        </c:when>
        <c:when test="${kyc.status == 'DECLINED'}">
            <p style="color:red;">KYC Declined ❌</p>
        </c:when>
        <c:otherwise>
            <p style="color:orange;">KYC Pending ⏳</p>
        </c:otherwise>
    </c:choose>
</c:if>


</body>
</html>
