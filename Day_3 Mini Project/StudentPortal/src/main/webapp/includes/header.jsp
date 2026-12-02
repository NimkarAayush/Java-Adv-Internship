<%@ page contentType="text/html; charset=UTF-8" %>
<style>
    body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f6f9; margin: 0; padding: 0; color: #333; }
    .navbar { background-color: #1e293b; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; color: white; }
    .navbar a { color: #cbd5e1; text-decoration: none; margin-left: 20px; font-weight: 500; }
    .navbar a:hover { color: white; }
    .container { max-width: 900px; margin: 30px auto; background: white; padding: 25px 30px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
    .form-group { margin-bottom: 15px; }
    label { display: block; font-weight: 600; margin-bottom: 5px; }
    input, select { width: 100%; padding: 10px; border: 1px solid #cbd5e1; border-radius: 5px; box-sizing: border-box; }
    .btn { background-color: #2563eb; color: white; border: none; padding: 10px 18px; border-radius: 5px; cursor: pointer; font-size: 15px; font-weight: 600; text-decoration: none; display: inline-block; }
    .btn:hover { background-color: #1d4ed8; }
    .alert-error { background-color: #fee2e2; color: #991b1b; padding: 10px 15px; border-radius: 5px; margin-bottom: 15px; }
    .alert-success { background-color: #dcfce7; color: #166534; padding: 10px 15px; border-radius: 5px; margin-bottom: 15px; }
    table { width: 100%; border-collapse: collapse; margin-top: 15px; }
    th, td { padding: 12px; text-align: left; border-bottom: 1px solid #e2e8f0; }
    th { background-color: #f8fafc; color: #475569; }
</style>

<div class="navbar">
    <div><strong>TCET Student Portal</strong> (MVC &amp; JSP)</div>
    <div>
        <a href="index.jsp">Home</a>
        <a href="register.jsp">Register Student</a>
        <a href="marks.jsp">Enter Marks</a>
        <a href="dashboard.jsp">Results Dashboard</a>
    </div>
</div>
