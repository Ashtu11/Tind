<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <title>Login</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-5" style="max-width: 520px;">
  <div class="card shadow-sm">
    <div class="card-body">
      <h3 class="mb-3">Login</h3>

      <#if error??>
        <div class="alert alert-danger">${error}</div>
      </#if>

      <form method="post" action="/login">
        <div class="mb-3">
          <label class="form-label">Username</label>
          <input class="form-control" name="username" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Password</label>
          <input class="form-control" type="password" name="password" required>
        </div>

        <button class="btn btn-primary w-100" type="submit">Sign in</button>
      </form>

      <div class="mt-3 text-center">
        <a href="/registration">Create account</a>
      </div>
    </div>
  </div>
</div>
</body>
</html>