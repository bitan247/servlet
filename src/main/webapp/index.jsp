<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
    <title>User Management</title>
</head>

<body>

<h2>Add New User</h2>

<form action="users" method="post">

    Name:
    <input type="text" name="name" required>
    <br><br>

    Email:
    <input type="email" name="email" required>
    <br><br>

    <button type="submit">
        Add User
    </button>

</form>


<br>

<a href="users">
    View All Users
</a>


</body>
</html>