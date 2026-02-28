<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <title>Registration</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-5" style="max-width: 600px;">
  <div class="card shadow-sm">
    <div class="card-body">
      <h3 class="mb-3">Registration</h3>

      <#if error??>
        <div class="alert alert-danger">${error}</div>
      </#if>

      <form method="post" action="/registration/create">
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">First name</label>
            <input class="form-control" name="firstname" required>
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">Last name</label>
            <input class="form-control" name="lastname" required>
          </div>
        </div>

        <div class="mb-3">
          <label class="form-label">Username</label>
          <input class="form-control" name="username" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Password (>= 3)</label>
          <input class="form-control" type="password" name="password" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Photo URL</label>
          <input class="form-control" name="photourl" required>
        </div>

        <button class="btn btn-success w-100" type="submit">Create</button>
      </form>

      <div class="mt-3 text-center">
        <a href="/login">Back to login</a>
      </div>
    </div>
  </div>
</div>
</body>
</html>